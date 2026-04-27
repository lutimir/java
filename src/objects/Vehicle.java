package objects;

import java.util.Objects;

/**
 * Trieda reprezentuje vozidlo, ktore moze byt poistene v poistovni.
 * Obsahuje evidencne cislo vozidla a jeho povodnu hodnotu.
 * Tieto atributy sa po vytvoreni objektu nemozu menit.
 */
public class Vehicle {
    /**
     * Evidencne cislo vozidla (ECV), musi mat presne 7 znakov
     * a moze obsahovat len velke pismena A-Z a cislice 0-9.
     */
    private final String licensePlate;

    /**
     * Povodna hodnota vozidla, musi byt kladne cislo.
     * Pouziva sa na vypocet poistneho a poistneho plnenia.
     */
    private final int originalValue;

    /**
     * Vytvori novy objekt vozidla s danym ECV a hodnotou.
     *
     * @param licensePlate Evidencne cislo vozidla, musi mat presne 7 znakov a obsahovat len velke pismena A-Z a cislice
     * @param originalValue Povodna hodnota vozidla, musi byt kladna
     * @throws IllegalArgumentException ak su vstupne parametre neplatne
     */
    public Vehicle(String licensePlate, int originalValue) {
        if (licensePlate == null) {
            throw new IllegalArgumentException("EČV nemôže byť null");
        }
        if (licensePlate.length() != 7) {
            throw new IllegalArgumentException("EČV musí mať presne 7 znakov");
        }
        if (!licensePlate.matches("[A-Z0-9]{7}")) {
            throw new IllegalArgumentException("EČV môže obsahovať len veľké písmená A-Z alebo číslice");
        }

        if (originalValue <= 0) {
            throw new IllegalArgumentException("Pôvodná hodnota vozidla musí byť pozitívna");
        }

        this.licensePlate = licensePlate;
        this.originalValue = originalValue;
    }

    /**
     * Vrati evidencne cislo vozidla.
     *
     * @return Evidencne cislo vozidla
     */
    public String getLicensePlate() {
        return licensePlate;
    }

    /**
     * Vrati povodnu hodnotu vozidla.
     *
     * @return Povodna hodnota vozidla
     */
    public int getOriginalValue() {
        return originalValue;
    }

    /**
     * Porovna, ci su dve vozidla rovnake.
     * Dve vozidla su rovnake, ak maju rovnake ECV a rovnaku povodnu hodnotu.
     *
     * @param o Objekt, s ktorym porovnavame toto vozidlo
     * @return true ak su vozidla rovnake, false v opacnom pripade
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return originalValue == vehicle.originalValue &&
                Objects.equals(licensePlate, vehicle.licensePlate);
    }

    /**
     * Vygeneruje hash kod pre pouzitie v hash-based kolekciach.
     * Metoda je konzistentna s metodou equals - ak su dve vozidla
     * rovnake podla equals, budu mat rovnaky hash kod.
     *
     * @return Hash kod tohto vozidla
     */
    @Override
    public int hashCode() {
        return Objects.hash(licensePlate, originalValue);
    }
}
