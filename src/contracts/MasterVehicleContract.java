package contracts;

import company.InsuranceCompany;
import objects.LegalForm;
import objects.Person;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Ramcova zmluva pre poistenie flotily vozidiel. Obsahuje viacero jednotlivych
 * zmluv na poistenie vozidiel pod jednou hlavnou zmluvou.
 */
public class MasterVehicleContract extends AbstractVehicleContract {
    /**
     * Mnozina dcerskych zmluv pre jednotlive vozidla patriace do flotily
     */
    private final Set<SingleVehicleContract> childContracts;

    /**
     * Vytvori novu ramcovu zmluvu pre flotilu vozidiel
     *
     * @param contractNumber Cislo zmluvy, musi byt jedinecne
     * @param insurer Poistovna, ktora vystavila zmluvu
     * @param beneficiary Opravnena osoba, moze byt null
     * @param policyHolder Poistnik, musi byt pravnicka osoba
     * @throws IllegalArgumentException ak poistnik nie je pravnicka osoba
     */
    public MasterVehicleContract(String contractNumber,
                                 InsuranceCompany insurer,
                                 Person beneficiary,
                                 Person policyHolder) {
        super(contractNumber, insurer, beneficiary, policyHolder, null, 0);

        if (policyHolder.getLegalForm() != LegalForm.LEGAL) {
            throw new IllegalArgumentException("Poistnik musi byt pravnicka osoba");
        }

        this.childContracts = new LinkedHashSet<>();
    }

    /**
     * Vrati mnozinu vsetkych dcerskych zmluv tejto ramcovej zmluvy
     *
     * @return Mnozina dcerskych zmluv v poradi ich pridania
     */
    public Set<SingleVehicleContract> getChildContracts() {
        return childContracts;
    }

    /**
     * Prida novu dcersku zmluvu do ramcovej zmluvy
     * Zmluva musi patrit rovnakej poistovni a mat rovnakeho poistnika ako tato ramcova zmluva
     * Po pridani je zmluva odstranena z kolekcii poistovne a poistnika
     *
     * @param contract Zmluva na jedno vozidlo, ktora ma byt pridana do ramcovej zmluvy
     * @throws IllegalArgumentException ak je zmluva null
     * @throws InvalidContractException ak zmluva nema rovnaku poistovnu alebo poistnika
     */
    public void requestAdditionOfChildContract(SingleVehicleContract contract) {
        if (contract == null) {
            throw new IllegalArgumentException("Zmluva nemoze byt null");
        }

        // Kontrola prislusnosti k tej istej poistovni
        if (contract.getInsurer() != this.getInsurer()) {
            throw new InvalidContractException("Zmluva musi patrit tej istej poistovni");
        }

        // Kontrola rovnakeho poistnika
        if (contract.getPolicyHolder() != this.getPolicyHolder()) {
            throw new InvalidContractException("Zmluva musi mat rovnakeho poistnika");
        }

        // Odstranenie zmluvy z poistovne a poistnika
        this.getInsurer().getContracts().remove(contract);
        contract.getPolicyHolder().removeContract(contract);

        // Pridanie do mnoziny dcerskych zmluv
        childContracts.add(contract);
    }

    /**
     * Zisti, ci je ramcova zmluva aktivna
     * Ramcova zmluva je aktivna, ak ma aspon jednu aktivnu dcersku zmluvu
     * Ak nema ziadne dcerske zmluvy, jej aktivita je urcena standardnym sposobom
     *
     * @return true ak je zmluva aktivna, false inak
     */
    @Override
    public boolean isActive() {
        if (childContracts.isEmpty()) {
            return super.isActive();
        }

        for (SingleVehicleContract contract : childContracts) {
            if (contract.isActive()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Deaktivuje tuto ramcovu zmluvu a vsetky jej dcerske zmluvy
     */
    @Override
    public void setInactive() {
        super.setInactive();

        for (SingleVehicleContract contract : childContracts) {
            contract.setInactive();
        }
    }

    /**
     * Vykona platbu na tejto ramcovej zmluve
     * Deleguje spracovanie platby na handler platieb poistovne
     *
     * @param amount Suma, ktora ma byt zaplatena
     */
    @Override
    public void pay(int amount) {
        this.getInsurer().getHandler().pay(this, amount);
    }

    /**
     * Aktualizuje zostatky na vsetkych dcerskych zmluvach
     * Deleguje aktualizaciu na poistovnu
     */
    @Override
    public void updateBalance() {
        this.getInsurer().chargePremiumOnContract(this);
    }
}
