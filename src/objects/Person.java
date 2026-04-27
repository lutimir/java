package objects;

import contracts.AbstractContract;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Trieda reprezentuje osobu v poistovacsom systeme. Osoba moze byt bud fyzicka (NATURAL)
 * identifikovana rodnym cislom, alebo pravnicka (LEGAL) identifikovana ICO.
 * Osoba moze mat viacero poistnych zmluv a moze byt prijemcom poistneho plnenia.
 */
public class Person {
    /**
     * Identifikator osoby - rodne cislo alebo ICO. Po vytvoreni osoby sa nemoze menit.
     */
    private final String id;

    /**
     * Pravna forma osoby - NATURAL pre fyzicku osobu, LEGAL pre pravnicku osobu.
     * Hodnota sa odvodzuje z ID a po vytvoreni sa nemoze menit.
     */
    private final LegalForm legalForm;

    /**
     * Kumulativna suma vyplatena osobe zo vsetkych poistnych udalosti.
     */
    private int paidOutAmount;

    /**
     * Mnozina vsetkych poistnych zmluv, kde je tato osoba poistnik.
     * Uchovava zmluvy v poradi ich pridania.
     */
    private final Set<AbstractContract> contracts;

    /**
     * Vytvori novu osobu s danym identifikatorom.
     *
     * @param id Identifikator osoby (rodne cislo alebo ICO)
     * @throws IllegalArgumentException ak je id null, prazdny retazec, alebo nie je platne rodne cislo ani ICO
     */
    public Person(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("ID nesmie byt null alebo prazdne");
        }

        // Identifikacia typu osoby podla ID
        if (isValidNationalId(id)) {
            this.legalForm = LegalForm.NATURAL;
        } else if (isValidCompanyId(id)) {
            this.legalForm = LegalForm.LEGAL;
        } else {
            throw new IllegalArgumentException("Neplatne ID: nie je ani platne rodne cislo, ani platne ICO");
        }

        this.id = id;
        this.paidOutAmount = 0;
        this.contracts = new LinkedHashSet<>(); // Zachovanie poradia vkladania
    }

    /**
     * Verejna staticka metoda na validaciu rodneho cisla.
     *
     * @param birthNumber Rodne cislo na validaciu
     * @return true ak je rodne cislo platne, false inak
     */
    public static boolean isValidBirthNumber(String birthNumber) {
        return isValidNationalId(birthNumber);
    }

    /**
     * Verejna staticka metoda na validaciu ICO.
     *
     * @param registrationNumber ICO na validaciu
     * @return true ak je ICO platne, false inak
     */
    public static boolean isValidRegistrationNumber(String registrationNumber) {
        return isValidCompanyId(registrationNumber);
    }

    /**
     * Privatna metoda na validaciu rodneho cisla.
     * Kontroluje format, dlzku, ciselny obsah, platnost datumu a kontrolny sucet.
     *
     * @param id Rodne cislo na validaciu
     * @return true ak je rodne cislo platne, false inak
     */
    private static boolean isValidNationalId(String id) {
        if (id == null) {
            return false;
        }

        // Kontrola, ci id obsahuje iba cislice a ma spravnu dlzku (9-10 znakov)
        if (!id.matches("\\d{9,10}")) {
            return false;
        }

        // Extrakcia roku, mesiaca a dna z rodneho cisla
        int year = Integer.parseInt(id.substring(0, 2));
        int month = Integer.parseInt(id.substring(2, 4));
        int day = Integer.parseInt(id.substring(4, 6));

        // Kontrola mesiaca - zeny maju k mesiacu pripocitanych 50
        boolean isWoman = false;
        if (month > 50) {
            isWoman = true;
            month -= 50;
        }

        // Mesiac musi byt v rozsahu 1-12
        if (month < 1 || month > 12) {
            return false;
        }

        // Upravy roku podla poctu cislic RC
        if (id.length() == 9) {
            // Pre 9-miestne RC (do roku 1953) musi byt rok <= 53
            if (year > 53) {
                return false;
            }
            year = year < 54 ? year + 1900 : year + 1800;
        } else {
            // 10-miestne RC (od roku 1954)
            year = year + (year < 54 ? 2000 : 1900);

            // Kontrola modulo 11 pre 10-miestne RC
            int sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += Integer.parseInt(id.substring(i, i+1)) * (i % 2 == 0 ? 1 : -1);
            }
            if (sum % 11 != 0) {
                return false;
            }
        }

        // Kontrola platnosti datumu
        try {
            LocalDate birthDate = LocalDate.of(year, month, day);
            return !birthDate.isAfter(LocalDate.now());
        } catch (DateTimeException e) {
            return false;
        }
    }

    /**
     * Privatna metoda na validaciu ICO.
     * Kontroluje, ci je retazec 6 alebo 8-miestne cislo.
     *
     * @param id ICO na validaciu
     * @return true ak je ICO platne, false inak
     */
    private static boolean isValidCompanyId(String id) {
        if (id == null) {
            return false;
        }

        // ICO je bud 6-miestne alebo 8-miestne cislo
        return id.matches("\\d{6}") || id.matches("\\d{8}");
    }

    /**
     * Prida zmluvu do mnoziny zmluv tejto osoby.
     *
     * @param contract Zmluva, ktora sa ma pridat
     * @throws IllegalArgumentException ak je contract null
     */
    public void addContract(AbstractContract contract) {
        if (contract == null) {
            throw new IllegalArgumentException("Zmluva nemoze byt null");
        }
        this.contracts.add(contract);
    }

    /**
     * Odstrani zmluvu z mnoziny zmluv tejto osoby.
     *
     * @param contract Zmluva, ktora sa ma odstranit
     * @throws IllegalArgumentException ak je contract null
     **********************************************************/
    public void removeContract(AbstractContract contract) {
        if (contract == null) {
            throw new IllegalArgumentException("Zmluva nemoze byt null");
        }
        this.contracts.remove(contract);
    }

    /**
     * Navysi sumu vyplatenu tejto osobe. Pouziva sa pri likvidacii poistnych udalosti.
     *
     * @param amount Suma, ktora sa ma vyplatit (musi byt kladna)
     * @throws IllegalArgumentException ak je amount nekladna hodnota
     */
    public void payout(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Vyplacana suma musi byt kladna");
        }
        this.paidOutAmount += amount;
    }

    /**
     * Vrati identifikator osoby (rodne cislo alebo ICO).
     *
     * @return Identifikator osoby
     */
    public String getId() {
        return id;
    }

    /**
     * Vrati pravnu formu osoby.
     *
     * @return NATURAL pre fyzicku osobu, LEGAL pre pravnicku osobu
     */
    public LegalForm getLegalForm() {
        return legalForm;
    }

    /**
     * Vrati celkovu sumu vyplatenu osobe zo vsetkych poistnych udalosti.
     *
     * @return Suma v peaznych jednotkach
     */
    public int getPaidOutAmount() {
        return paidOutAmount;
    }

    /**
     * Vrati mnozinu vsetkych zmluv, kde je tato osoba poistnik.
     *
     * @return Modifikovatelna mnozina zmluv
     */
    public Set<AbstractContract> getContracts() {
        return contracts;
    }

    /**
     * Porovna, ci su dve osoby rovnake.
     * Osoby su povazovane za rovnake, ak maju rovnake ID.
     *
     * @param o Objekt, s ktorym porovnavame tuto osobu
     * @return true ak su osoby rovnake, false v opacnom pripade
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    /**
     * Vygeneruje hash kod pre pouzitie v hash-based kolekciach.
     *
     * @return Hash kod tejto osoby
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
