package contracts;

import company.InsuranceCompany;
import objects.Person;
import payment.ContractPaymentData;

// Abstraktna trieda pre vsetky zmluvy, ktore sa tykaju vozidiel.
// Dedi od AbstractContract a pridava atribut beneficiary (opravnena osoba).
public abstract class AbstractVehicleContract extends AbstractContract {
    // Opravnena osoba, ktorej sa vyplaca poistne plnenie (moze byt null).
    // Ak je null, plnenie sa vyplaca poistnikovi.
    protected Person beneficiary;

    // Konstruktor nastavuje vsetky potrebne atributy podla UML.
    // Poradie a typy parametrov musia byt presne podla UML diagramu.
    // contractNumber - cislo zmluvy (nesmie byt null alebo prazdne)
    // insurer - poistovna (nesmie byt null)
    // beneficiary - opravnena osoba (moze byt null, nesmie byt rovnaka ako policyHolder)
    // policyHolder - poistnik (nesmie byt null)
    // contractPaymentData - platobne udaje (mozu byt null len pre MasterVehicleContract)
    // coverageAmount - vyska poistneho plnenia (nesmie byt zaporna)
    public AbstractVehicleContract(
            String contractNumber,
            InsuranceCompany insurer,
            Person beneficiary,
            Person policyHolder,
            ContractPaymentData contractPaymentData,
            int coverageAmount
    ) {
        // Volanie konstruktoru nadtriedy AbstractContract
        super(contractNumber, insurer, policyHolder, contractPaymentData, coverageAmount);

        // Ak je beneficiary rovnaky ako policyHolder, vyhod vynimku
        if (beneficiary != null && beneficiary.equals(policyHolder)) {
            throw new IllegalArgumentException("Opravnena osoba nemoze byt rovnaka ako poistnik");
        }
        this.beneficiary = beneficiary;
    }

    // Vrati opravnenu osobu (moze byt null)
    public Person getBeneficiary() { return beneficiary; }

    // Nastavi novu opravnenou osobu (nesmie byt rovnaka ako poistnik)
    public void setBeneficiary(Person beneficiary) {
        if (beneficiary != null && beneficiary.equals(getPolicyHolder())) {
            throw new IllegalArgumentException("Opravnena osoba nemoze byt rovnaka ako poistnik");
        }
        this.beneficiary = beneficiary;
    }
}