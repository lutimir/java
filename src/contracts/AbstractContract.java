package contracts;

import company.InsuranceCompany;
import objects.Person;
import payment.ContractPaymentData;


public abstract class AbstractContract {//** Abstraktna trieda, ktora predstavuje zaklad pre vsetky poistne zmluvy
    private final String contractNumber;     // Sucastou triedy je privatny, nemenny retazec - cislo zmluvy
    // Chranena, nemenna referencia na poistovnu
    protected final InsuranceCompany insurer;
    // Chranena, nemenna referencia na poistnika (osobu, ktora uzatvorila zmluvu)
    protected final Person policyHolder;
    // Chranena, nemenna referencia na platobne udaje zmluvy
    protected final ContractPaymentData contractPaymentData;
    // Chranena vyska poistneho plnenia (moze sa menit cez setCoverageAmount)
    protected int coverageAmount;
    // Chraneny priznak, ci je zmluva aktivna (true = ziva, false = neaktivna)
    protected boolean isActive;

    // Konstruktor nastavuje vsetky atributy a kontroluje ich platnost
    public AbstractContract(String contractNumber, InsuranceCompany insurer, Person policyHolder,
                            ContractPaymentData contractPaymentData, int coverageAmount) {
        // Kontrola, ci cislo zmluvy nie je null alebo prazdne
        if (contractNumber == null || contractNumber.isEmpty()) {
            throw new IllegalArgumentException("Cislo zmluvy nemoze byt null alebo prazdne");
        }
        // Kontrola, ci insurer nie je null
        if (insurer == null) {
            throw new IllegalArgumentException("Poistovatel nemoze byt null");
        }
        // Kontrola, ci policyHolder nie je null
        if (policyHolder == null) {
            throw new IllegalArgumentException("Poistnik nemoze byt null");
        }




        // Platobne udaje mozu byt null iba pre MasterVehicleContract**********
        boolean isMasterVehicle = this.getClass().getSimpleName().equals("MasterVehicleContract");
        if (contractPaymentData == null && !isMasterVehicle) {
            throw new IllegalArgumentException("Platobne udaje zmluvy nemozu byt null");
        }
        //*******************************************

        // Kontrola, ci vyska poistneho plnenia nie je zaporna
        if (coverageAmount < 0) {
            throw new IllegalArgumentException("Vyska poistneho plnenia musi byt nezaporna");
        }

        this.contractNumber = contractNumber;
        this.insurer = insurer;
        this.policyHolder = policyHolder;
        this.contractPaymentData = contractPaymentData;
        this.coverageAmount = coverageAmount;
        this.isActive = true; // Nova zmluva je vzdy aktivna
    }

    // Vrati cislo zmluvy
    public String getContractNumber() { return contractNumber; }

    // Vrati poistnika
    public Person getPolicyHolder() { return policyHolder; }

    // Vrati poistovnu
    public InsuranceCompany getInsurer() { return insurer; }

    // Vrati vysku poistneho plnenia
    public int getCoverageAmount() { return coverageAmount; }

    // Nastavi novu vysku poistneho plnenia (musi byt nezaporna)
    public void setCoverageAmount(int coverageAmount) {
        if (coverageAmount < 0)
            throw new IllegalArgumentException("Vyska poistneho plnenia musi byt nezaporna");
        this.coverageAmount = coverageAmount;
    }

    // Vrati, ci je zmluva aktivna
    public boolean isActive() { return isActive; }

    // Nastavi zmluvu ako neaktivnu
    public void setInactive() { this.isActive = false; }

    // Vrati platobne udaje zmluvy
    public ContractPaymentData getContractPaymentData() { return contractPaymentData; }



    // Zaplati zmluvu (vola spravnu metodu v PaymentHandler)
    public void pay(int amount) { this.getInsurer().getHandler().pay(this, amount); }

    // Aktualizuje nedoplatok na zmluve (vola spravnu metodu v InsuranceCompany)
    public void updateBalance() { this.getInsurer().chargePremiumOnContract(this); }
}
