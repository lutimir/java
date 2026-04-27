package contracts;

import company.InsuranceCompany;
import objects.Person;
import objects.Vehicle;
import payment.ContractPaymentData;

import java.util.Objects;

/**
 * Trieda SingleVehicleContract reprezentuje poistnu zmluvu pre jedno vozidlo (PZP).
 * Dedi od AbstractVehicleContract a pridava referenciu na poistene vozidlo.
 * Tato trieda umoznuje vytvorit zmluvu pre konkretne vozidlo s definovanymi
 * parametrami poistenia.
 */
public class SingleVehicleContract extends AbstractVehicleContract {
    /**
     * Poistene vozidlo, ktore je predmetom tejto poistnej zmluvy.
     * Po inicializacii sa uz nemeni (final).
     */
    private final Vehicle insuredVehicle;

    /**
     * Vytvori novu poistnu zmluvu pre jedno vozidlo (PZP).
     *
     * @param contractNumber Jedinecne cislo zmluvy, ktore identifikuje tuto zmluvu
     * @param insurer Poistovna, ktora vystavila tuto zmluvu
     * @param beneficiary Opravnena osoba, ktora dostane poistne plnenie v pripade poistnej udalosti (moze byt null)
     * @param policyHolder Poistnik, ktory uzatvoril zmluvu s poistovnou
     * @param contractPaymentData Platobne udaje zmluvy (vyska poistneho, frekvencia platieb atd.)
     * @param coverageAmount Vyska poistneho plnenia v pripade poistnej udalosti
     * @param vehicleToInsure Vozidlo, ktore ma byt poistene touto zmluvou
     * @throws IllegalArgumentException ak je vehicleToInsure null alebo contractPaymentData null
     */
    public SingleVehicleContract(
            String contractNumber,
            InsuranceCompany insurer,
            Person beneficiary,
            Person policyHolder,
            ContractPaymentData contractPaymentData,
            int coverageAmount,
            Vehicle vehicleToInsure
    ) {
        // Volanie konstruktora nadtriedy so spravnymi parametrami
        super(contractNumber, insurer, beneficiary, policyHolder, contractPaymentData, coverageAmount);

        // Kontrola, ci je vozidlo specifikovane
        if (vehicleToInsure == null) {
            throw new IllegalArgumentException("Vozidlo na poistenie nemoze byt null");
        }
        // Kontrola, ci su platobne udaje specifikovane
        if (contractPaymentData == null) {
            throw new IllegalArgumentException("Platobne udaje zmluvy nemozu byt null");
        }
        this.insuredVehicle = vehicleToInsure;
    }

    /**
     * Vrati poistene vozidlo, ktore je predmetom tejto zmluvy.
     *
     * @return Poistene vozidlo
     */
    public Vehicle getInsuredVehicle() {
        return insuredVehicle;
    }

    /**
     * Porovna, ci su dve zmluvy totozne.
     * Dve zmluvy su povazovane za rovnake, ak maju rovnake cislo zmluvy a rovnaku poistovnu.
     *
     * @param obj Objekt, s ktorym porovnavame tuto zmluvu
     * @return true ak su zmluvy rovnake, false v opacnom pripade
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        SingleVehicleContract other = (SingleVehicleContract) obj;
        return getContractNumber().equals(other.getContractNumber()) &&
                getInsurer().equals(other.getInsurer());
    }

    /**
     * Vygeneruje hash kod pre pouzitie v hash-based kolekciach.
     * Metoda je konzistentna s metodou equals - ak su dve zmluvy rovnake podla equals,
     * budu mat rovnaky hash kod.
     *
     * @return Hash kod tejto zmluvy
     */
    @Override
    public int hashCode() {
        return Objects.hash(getContractNumber(), getInsurer());
    }
}
