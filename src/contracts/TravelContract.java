package contracts;

import company.InsuranceCompany;
import objects.LegalForm;
import objects.Person;
import payment.ContractPaymentData;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

// Trieda TravelContract reprezentuje cestovne poistenie
// Dedi od AbstractContract a pridava mnozinu poistenych osob
public class TravelContract extends AbstractContract {
    // Mnozina poistenych osob - nemeni sa po vytvoreni zmluvy (final)
    private final Set<Person> insuredPersons;

    /**
     * Konstruktor pre cestovne poistenie
     * @param contractNumber cislo zmluvy
     * @param insurer poistovna
     * @param policyHolder poistnik
     * @param contractPaymentData platobne udaje zmluvy
     * @param coverageAmount vyska poistneho plnenia
     * @param personsToInsure mnozina osob, ktore maju byt poistene
     */
    public TravelContract(String contractNumber,
                          InsuranceCompany insurer,
                          Person policyHolder,
                          ContractPaymentData contractPaymentData,
                          int coverageAmount,
                          Set<Person> personsToInsure) {
        // Volanie konstruktora nadtriedy
        super(contractNumber, insurer, policyHolder, contractPaymentData, coverageAmount);

        // Validacia parametrov - mnozina osob nemoze byt null
        if (personsToInsure == null) {
            throw new IllegalArgumentException("Množina osôb na poistenie nemôže byť null");
        }
        // Mnozina osob nemoze byt prazdna
        if (personsToInsure.isEmpty()) {
            throw new IllegalArgumentException("Množina osôb na poistenie nemôže byť prázdna");
        }

        // Kontrola, ci su vsetky osoby fyzicke (nie pravnicke)
        for (Person person : personsToInsure) {
            if (person.getLegalForm() != LegalForm.NATURAL) {
                throw new IllegalArgumentException("V cestovnom poistení môžu byť poistené len fyzické osoby");
            }
        }

        // Vytvorenie nemenitelnej kopie mnoziny osob
        // Collections.unmodifiableSet zajisti, ze obsah nebude mozne menit
        // new HashSet<>() vytvori novu kopiu, takze zmeny v povodnej mnozine sa neprenesie
        this.insuredPersons = Collections.unmodifiableSet(new HashSet<>(personsToInsure));
    }

    /**
     * @return mnozina poistenych osob
     */
    public Set<Person> getInsuredPersons() {
        return insuredPersons;
    }

    /**
     * Porovnava dve zmluvy podla cisla zmluvy a poistovatela
     * @param obj objekt na porovnanie
     * @return true ak su zmluvy rovnake
     */

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;  // Ten isty objekt
        if (obj == null || getClass() != obj.getClass()) return false;  // Rozny typ alebo null
        TravelContract other = (TravelContract) obj;
        return getContractNumber().equals(other.getContractNumber()) &&  // Porovnanie cisla zmluvy
                getInsurer().equals(other.getInsurer());  // Porovnanie poistovatela
    }

    /**
     * Generuje hash kod pre pouzitie v hash-based kolekciach
     * @return hash kod
     */
    @Override
    public int hashCode() {
        return Objects.hash(getContractNumber(), getInsurer());
    }
}
