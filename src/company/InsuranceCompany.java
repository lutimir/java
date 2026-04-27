package company;

import contracts.*;
import objects.Person;
import objects.Vehicle;
import payment.ContractPaymentData;
import payment.PaymentHandler;
import payment.PremiumPaymentFrequency;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Trieda InsuranceCompany reprezentuje poistovnu, ktora spravuje poistne zmluvy,
 * vytvara nove zmluvy, spracovava platby a poistne udalosti.
 */
public class InsuranceCompany {
    // Mnozina vsetkych zmluv, ktore poistovna spravuje - zachovava poradie vkladania
    private final Set<AbstractContract> contracts;

    // Handler na spracovanie platieb na zmluvach
    private final PaymentHandler handler;

    // Aktualny cas v systeme poistovne - pouziva sa na riadenie splatnosti
    private LocalDateTime currentTime;

    /**
     * Konstruktor pre poistovnu
     * @param currentTime Pociatocny cas poistovne - nesmie byt null
     * @throws IllegalArgumentException ak je currentTime null
     */
    public InsuranceCompany(LocalDateTime currentTime) {
        if (currentTime == null) {
            throw new IllegalArgumentException("Aktualny cas nemoze byt null");
        }
        this.currentTime = currentTime;
        this.contracts = new LinkedHashSet<>();  // Zachovava poradie vkladania
        this.handler = new PaymentHandler(this);
    }

    // Zakladne gettery a settery

    /**
     * Vrati aktualny cas v systeme poistovne
     * @return Aktualny cas
     */
    public LocalDateTime getCurrentTime() {
        return currentTime;
    }

    /**
     * Nastavi aktualny cas v systeme poistovne
     * @param currentTime Novy cas - nesmie byt null
     * @throws IllegalArgumentException ak je currentTime null
     */
    public void setCurrentTime(LocalDateTime currentTime) {
        if (currentTime == null) throw new IllegalArgumentException("Aktualny cas nemoze byt null");
        this.currentTime = currentTime;
    }

    /**
     * Vrati mnozinu vsetkych zmluv spravovanych poistovnou
     * @return Mnozina zmluv
     */
    public Set<AbstractContract> getContracts() {
        return contracts;
    }

    /**
     * Vrati handler platieb pouzivany poistovnou
     * @return Handler platieb
     */
    public PaymentHandler getHandler() {
        return handler;
    }

    /**
     * Vytvori novu zmluvu pre poistenie vozidla
     *
     * @param contractNumber Cislo zmluvy - musi byt unikatne v ramci poistovne
     * @param beneficiary Opravnena osoba - moze byt null
     * @param policyHolder Poistnik - nesmie byt null
     * @param proposedPremium Navrhovane poistne - musi byt dostatocne vysoke
     * @param proposedPaymentFrequency Frekvencia platieb - nesmie byt null
     * @param vehicleToInsure Vozidlo na poistenie - nesmie byt null
     * @return Novovytvorena zmluva na poistenie vozidla
     * @throws IllegalArgumentException ak su vstupne parametre neplatne
     */
    public SingleVehicleContract insureVehicle(String contractNumber, Person beneficiary, Person policyHolder,
                                               int proposedPremium, PremiumPaymentFrequency proposedPaymentFrequency,
                                               Vehicle vehicleToInsure) {
        // Validacia vstupnych parametrov
        if (vehicleToInsure == null) throw new IllegalArgumentException("Vozidlo nemoze byt null");
        if (proposedPaymentFrequency == null) throw new IllegalArgumentException("Frekvencia platieb nemoze byt null");

        // Kontrola unikatnosti cisla zmluvy
        for (AbstractContract contract : contracts) {
            if (contract.getContractNumber().equals(contractNumber)) {
                throw new IllegalArgumentException("Zmluva s cislom " + contractNumber + " uz existuje");
            }
        }

        // Vypocet a kontrola rocneho poistneho - musi byt aspon 2% z hodnoty vozidla
        int annualPremium = calculateAnnualPremium(proposedPremium, proposedPaymentFrequency);
        int minimumAnnualPremium = (int) (vehicleToInsure.getOriginalValue() * 0.02);
        if (annualPremium < minimumAnnualPremium) {
            throw new IllegalArgumentException("Rocne poistne musi byt aspon 2% z hodnoty vozidla");
        }

        // Vytvorenie platobnych udajov
        ContractPaymentData paymentData = new ContractPaymentData(
                proposedPremium, proposedPaymentFrequency, currentTime, 0
        );

        // Vyska poistneho plnenia je polovica hodnoty vozidla
        int coverageAmount = vehicleToInsure.getOriginalValue() / 2;

        // Vytvorenie zmluvy
        SingleVehicleContract contract = new SingleVehicleContract(
                contractNumber, this, beneficiary, policyHolder, paymentData, coverageAmount, vehicleToInsure
        );

        // Aktualizacia nedoplatku
        chargePremiumOnContract(contract);

        // Pridanie zmluvy do kolekcii
        contracts.add(contract);
        policyHolder.addContract(contract);

        return contract;
    }

    /**
     * Vytvori novu zmluvu pre cestovne poistenie osob
     *
     * @param contractNumber Cislo zmluvy - musi byt unikatne v ramci poistovne
     * @param policyHolder Poistnik - nesmie byt null
     * @param proposedPremium Navrhovane poistne - musi byt dostatocne vysoke
     * @param proposedPaymentFrequency Frekvencia platieb - nesmie byt null
     * @param personsToInsure Osoby na poistenie - nesmie byt null ani prazdna mnozina
     * @return Novovytvorena zmluva na cestovne poistenie
     * @throws IllegalArgumentException ak su vstupne parametre neplatne
     */
    public TravelContract insurePersons(String contractNumber, Person policyHolder, int proposedPremium,
                                        PremiumPaymentFrequency proposedPaymentFrequency, Set<Person> personsToInsure) {
        // Validacia vstupnych parametrov
        if (personsToInsure == null || personsToInsure.isEmpty()) {
            throw new IllegalArgumentException("Mnozina osob na poistenie nemoze byt null ani prazdna");
        }
        if (proposedPaymentFrequency == null) {
            throw new IllegalArgumentException("Frekvencia platieb nemoze byt null");
        }

        // Kontrola unikatnosti cisla zmluvy
        for (AbstractContract contract : contracts) {
            if (contract.getContractNumber().equals(contractNumber)) {
                throw new IllegalArgumentException("Zmluva s cislom " + contractNumber + " uz existuje");
            }
        }

        // Vypocet a kontrola rocneho poistneho - musi byt aspon 5-nasobok poctu poistenych osob
        int annualPremium = calculateAnnualPremium(proposedPremium, proposedPaymentFrequency);
        int minimumAnnualPremium = 5 * personsToInsure.size();
        if (annualPremium < minimumAnnualPremium) {
            throw new IllegalArgumentException("Rocne poistne musi byt aspon 5-nasobok poctu poistenych osob");
        }

        // Vytvorenie platobnych udajov
        ContractPaymentData paymentData = new ContractPaymentData(
                proposedPremium, proposedPaymentFrequency, currentTime, 0
        );

        // Vyska poistneho plnenia je 10-nasobok poctu poistenych osob
        int coverageAmount = 10 * personsToInsure.size();

        // Vytvorenie zmluvy
        TravelContract contract = new TravelContract(
                contractNumber, this, policyHolder, paymentData, coverageAmount, personsToInsure
        );

        // Aktualizacia nedoplatku
        chargePremiumOnContract(contract);

        // Pridanie zmluvy do kolekcii
        contracts.add(contract);
        policyHolder.addContract(contract);

        return contract;
    }

    /**
     * Vytvori novu ramcovu zmluvu pre flotilu vozidiel
     *
     * @param contractNumber Cislo zmluvy - musi byt unikatne v ramci poistovne
     * @param beneficiary Opravnena osoba - moze byt null
     * @param policyHolder Poistnik - nesmie byt null, musi byt pravnicka osoba
     * @return Novovytvorena ramcova zmluva
     * @throws IllegalArgumentException ak su vstupne parametre neplatne
     */
    public MasterVehicleContract createMasterVehicleContract(String contractNumber, Person beneficiary, Person policyHolder) {
        // Kontrola unikatnosti cisla zmluvy
        for (AbstractContract contract : contracts) {
            if (contract.getContractNumber().equals(contractNumber)) {
                throw new IllegalArgumentException("Zmluva s cislom " + contractNumber + " uz existuje");
            }
        }

        // Vytvorenie ramcovej zmluvy (konstruktor vyhodi vynimku ak poistnik nie je pravnicka osoba)
        MasterVehicleContract contract = new MasterVehicleContract(
                contractNumber, this, beneficiary, policyHolder
        );

        // Pridanie zmluvy do kolekcii
        contracts.add(contract);
        policyHolder.addContract(contract);

        return contract;
    }

    /**
     * Presunie zmluvu na jedno vozidlo do ramcovej zmluvy
     *
     * @param masterVehicleContract Ramcova zmluva - nesmie byt null
     * @param singleVehicleContract Zmluva na jedno vozidlo - nesmie byt null
     * @throws IllegalArgumentException ak su parametre null
     * @throws InvalidContractException ak nie su splnene podmienky pre presun
     */
    public void moveSingleVehicleContractToMasterVehicleContract(MasterVehicleContract masterVehicleContract,
                                                                 SingleVehicleContract singleVehicleContract) {
        if (masterVehicleContract == null || singleVehicleContract == null) {
            throw new IllegalArgumentException("Parametre nemozu byt null");
        }

        if (!masterVehicleContract.isActive() || !singleVehicleContract.isActive()) {
            throw new InvalidContractException("Obe zmluvy musia byt aktivne");
        }

        if (masterVehicleContract.getInsurer() != this || singleVehicleContract.getInsurer() != this) {
            throw new InvalidContractException("Zmluvy musia patrit tejto poistovni");
        }

        if (masterVehicleContract.getPolicyHolder() != singleVehicleContract.getPolicyHolder()) {
            throw new InvalidContractException("Zmluvy musia mat rovnakeho poistnika");
        }

        // Ziskanie poistnika
        Person policyHolder = singleVehicleContract.getPolicyHolder();

        // Odstranenie zmluvy z mnoziny zmluv poistovne
        contracts.remove(singleVehicleContract);

        // Odstranenie zmluvy z mnoziny zmluv poistnika
        policyHolder.removeContract(singleVehicleContract);

        // Pridanie do ramcovej zmluvy
        masterVehicleContract.requestAdditionOfChildContract(singleVehicleContract);
    }

    /**
     * Aktualizuje nedoplatky na vsetkych aktivnych zmluvach
     */
    public void chargePremiumsOnContracts() {
        for (AbstractContract contract : contracts) {
            if (contract.isActive()) {
                contract.updateBalance();
            }
        }
    }

    /**
     * Vypocita rocne poistne na zaklade navrhovaneho poistneho a frekvencie platieb
     *
     * @param proposedPremium Navrhovane poistne na jedno obdobie
     * @param frequency Frekvencia platieb
     * @return Rocne poistne
     */
    private int calculateAnnualPremium(int proposedPremium, PremiumPaymentFrequency frequency) {
        int paymentsPerYear = 12 / frequency.getValueInMonths();
        return proposedPremium * paymentsPerYear;
    }

    /**
     * Aktualizuje nedoplatok na konkretnej zmluve
     *
     * @param contract Zmluva na aktualizaciu
     */
    public void chargePremiumOnContract(AbstractContract contract) {
        while (!currentTime.isBefore(contract.getContractPaymentData().getNextPaymentTime())) {
            int currentBalance = contract.getContractPaymentData().getOutstandingBalance();
            int premium = contract.getContractPaymentData().getPremium();
            contract.getContractPaymentData().setOutstandingBalance(currentBalance + premium);
            contract.getContractPaymentData().updateNextPaymentTime();
        }
    }

    /**
     * Aktualizuje nedoplatky na vsetkych aktivnych dcerskych zmluvach ramcovej zmluvy
     *
     * @param contract Ramcova zmluva na aktualizaciu
     */
    public void chargePremiumOnContract(MasterVehicleContract contract) {
        for (SingleVehicleContract child : contract.getChildContracts()) {
            if (child.isActive()) {
                chargePremiumOnContract(child);
            }
        }
    }

    /**
     * Spracuje poistnu udalost na zmluve pre jedno vozidlo
     *
     * @param singleVehicleContract Zmluva s poistnou udalostou
     * @param expectedDamages Ocakavana vyska skody
     * @throws IllegalArgumentException ak su parametre neplatne
     * @throws InvalidContractException ak zmluva nie je aktivna
     */
    public void processClaim(SingleVehicleContract singleVehicleContract, int expectedDamages) {
        // Validacia vstupnych parametrov
        if (singleVehicleContract == null || expectedDamages <= 0) {
            throw new IllegalArgumentException("Neplatne argumenty");
        }

        // Kontrola aktivity zmluvy
        if (!singleVehicleContract.isActive()) {
            throw new InvalidContractException("Zmluva nie je aktivna");
        }

        // Urcenie prijemcu poistneho plnenia
        Person recipient = singleVehicleContract.getBeneficiary();
        if (recipient == null) {
            recipient = singleVehicleContract.getPolicyHolder();
        }

        // Vyplatenie poistneho plnenia
        recipient.payout(singleVehicleContract.getCoverageAmount());

        // Kontrola totalnej skody (70% hodnoty vozidla)
        int vehicleValue = singleVehicleContract.getInsuredVehicle().getOriginalValue();
        double exactDamageThreshold = vehicleValue * 0.7;

        // Ak ide o totalnu skodu, zmluva sa deaktivuje
        if (expectedDamages >= exactDamageThreshold) {
            singleVehicleContract.setInactive();
        }
    }

    /**
     * Spracuje poistnu udalost na cestovnej zmluve
     *
     * @param travelContract Zmluva s poistnou udalostou
     * @param affectedPersons Osoby zasiahnute poistnou udalostou
     * @throws IllegalArgumentException ak su parametre neplatne
     * @throws InvalidContractException ak zmluva nie je aktivna
     */
    public void processClaim(TravelContract travelContract, Set<Person> affectedPersons) {
        // Validacia vstupnych parametrov
        if (travelContract == null || affectedPersons == null || affectedPersons.isEmpty()) {
            throw new IllegalArgumentException("Neplatne argumenty");
        }

        // Kontrola, ci su vsetky zasiahnute osoby poistene v zmluve
        if (!travelContract.getInsuredPersons().containsAll(affectedPersons)) {
            throw new IllegalArgumentException("Niektore postihnutе osoby nie su poistene na tejto zmluve");
        }

        // Kontrola aktivity zmluvy
        if (!travelContract.isActive()) {
            throw new InvalidContractException("Zmluva nie je aktivna");
        }

        // Vypocet poistneho plnenia na osobu
        int payoutPerPerson = travelContract.getCoverageAmount() / affectedPersons.size();

        // Vyplatenie poistneho plnenia vsetkym zasiahnutym osobam
        for (Person person : affectedPersons) {
            person.payout(payoutPerPerson);
        }

        // Deaktivacia zmluvy po poistnej udalosti
        travelContract.setInactive();
    }
}
