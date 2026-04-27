package payment;

import company.InsuranceCompany;
import contracts.AbstractContract;
import contracts.InvalidContractException;
import contracts.MasterVehicleContract;
import contracts.SingleVehicleContract;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Trieda PaymentHandler zabezpečuje správu platieb pre poisťovací systém.
 * Zodpovedá za spracovanie platieb na zmluvách a uchovávanie histórie platieb.
 */
public class PaymentHandler {
    // Referencia na poisťovňu, ktorej tento handler patrí - nemení sa po vytvorení
    private final InsuranceCompany insurer;

    // História platieb - mapuje zmluvy na zoradené množiny platieb
    // TreeSet zabezpečuje zoradenie platieb podľa času (od najstaršej po najnovšiu)
    private final Map<AbstractContract, Set<PaymentInstance>> paymentHistory;

    /**
     * Konštruktor pre PaymentHandler
     *
     * @param insurer poisťovateľ - nesmie byť null
     * @throws IllegalArgumentException ak je insurer null
     */
    public PaymentHandler(InsuranceCompany insurer) {
        // Validácia vstupného parametra
        if (insurer == null) {
            throw new IllegalArgumentException("Poisťovateľ nemôže byť null");
        }
        this.insurer = insurer;

        // Inicializácia prázdnej histórie platieb
        this.paymentHistory = new HashMap<>();
    }

    /**
     * @return poisťovateľ
     */
    public InsuranceCompany getInsurer() {
        return insurer;
    }

    /**
     * @return história platieb
     */
    public Map<AbstractContract, Set<PaymentInstance>> getPaymentHistory() {
        return paymentHistory;
    }

    /**
     * Realizuje platbu na bežnej zmluve (všetky okrem rámcovej)
     * Zníži nedoplatok a zaznamená platbu do histórie
     *
     * @param contract zmluva, na ktorej sa má vykonať platba
     * @param amount suma platby
     * @throws IllegalArgumentException ak je contract null alebo amount nekladný
     * @throws InvalidContractException ak zmluva nie je aktívna alebo nepatrí tejto poisťovni
     */
    public void pay(AbstractContract contract, int amount) {
        // Validácia vstupov
        if (contract == null || amount <= 0) {
            throw new IllegalArgumentException("Zmluva nemôže byť null a suma musí byť kladná");
        }

        // Validácia zmluvy - musí byť aktívna a patriť tejto poisťovni
        if (!contract.isActive() || contract.getInsurer() != insurer) {
            throw new InvalidContractException("Zmluva nie je aktívna alebo nepatrí tejto poisťovni");
        }

        // Zníženie nedoplatku na zmluve (môže vytvoriť aj preplatok)
        contract.getContractPaymentData().setOutstandingBalance(
                contract.getContractPaymentData().getOutstandingBalance() - amount
        );

        // Vytvorenie a uloženie záznamu o platbe
        PaymentInstance payment = new PaymentInstance(insurer.getCurrentTime(), amount);

        // Ak zmluva ešte nemá históriu platieb, vytvorí novú množinu
        if (!paymentHistory.containsKey(contract)) {
            paymentHistory.put(contract, new TreeSet<>());
        }

        // Pridanie záznamu o platbe do histórie
        paymentHistory.get(contract).add(payment);
    }

    /**
     * Realizuje platbu na rámcovej zmluve - rozdelí platbu medzi dcérske zmluvy
     * podľa logiky určenej v zadaní (najprv uhrádza nedoplatky, potom vytvára preplatky)
     *
     * @param contract rámcová zmluva, na ktorej sa má vykonať platba
     * @param amount suma platby
     * @throws IllegalArgumentException ak je contract null alebo amount nekladný
     * @throws InvalidContractException ak zmluva nie je aktívna, nepatrí tejto poisťovni alebo nemá dcérske zmluvy
     */
    public void pay(MasterVehicleContract contract, int amount) {
        // Validácia vstupov
        if (contract == null || amount <= 0) {
            throw new IllegalArgumentException("Zmluva nemôže byť null a suma musí byť kladná");
        }

        // Validácia zmluvy - musí byť aktívna, patriť tejto poisťovni a mať dcérske zmluvy
        if (!contract.isActive() || contract.getInsurer() != insurer || contract.getChildContracts().isEmpty()) {
            throw new InvalidContractException("Zmluva nie je aktívna, nepatrí tejto poisťovni alebo nemá dcérske zmluvy");
        }

        int remainingAmount = amount;

        // Prvý prechod: Uhradiť nedoplatky na všetkých dcérskych zmluvách
        for (SingleVehicleContract childContract : contract.getChildContracts()) {
            if (childContract.isActive()) {
                int outstandingBalance = childContract.getContractPaymentData().getOutstandingBalance();
                if (outstandingBalance > 0) {
                    if (remainingAmount >= outstandingBalance) {
                        // Uhradiť celý nedoplatok
                        childContract.getContractPaymentData().setOutstandingBalance(0);
                        remainingAmount -= outstandingBalance;
                    } else {
                        // Uhradiť časť nedoplatku
                        childContract.getContractPaymentData().setOutstandingBalance(
                                outstandingBalance - remainingAmount
                        );
                        remainingAmount = 0;
                        break;  // Peniaze sa minuli
                    }
                }
            }
        }

        // Ďalšie prechody: Vytvárať preplatky vo výške premium na aktívnych zmluvách
        while (remainingAmount > 0) {
            boolean anyPaymentMade = false;

            for (SingleVehicleContract childContract : contract.getChildContracts()) {
                if (childContract.isActive()) {
                    int premium = childContract.getContractPaymentData().getPremium();

                    if (remainingAmount >= premium) {
                        // Vytvoriť preplatok vo výške celého premium
                        childContract.getContractPaymentData().setOutstandingBalance(
                                childContract.getContractPaymentData().getOutstandingBalance() - premium
                        );
                        remainingAmount -= premium;
                        anyPaymentMade = true;
                    } else {
                        // Vytvoriť čiastočný preplatok
                        childContract.getContractPaymentData().setOutstandingBalance(
                                childContract.getContractPaymentData().getOutstandingBalance() - remainingAmount
                        );
                        remainingAmount = 0;
                        anyPaymentMade = true;
                        break;  // Peniaze sa minuli
                    }
                }
            }

            // Kontrola, či sa v danom cykle podarilo vykonať aspoň jednu platbu
            // Ak nie, ukončíme cyklus (zabezpečuje ukončenie cyklu, ak by všetky dcérske zmluvy boli neaktívne)
            if (!anyPaymentMade) {
                break;
            }
        }

        // Zaznamenanie platby do histórie rámcovej zmluvy
        PaymentInstance payment = new PaymentInstance(insurer.getCurrentTime(), amount);
        if (!paymentHistory.containsKey(contract)) {
            paymentHistory.put(contract, new TreeSet<>());
        }
        paymentHistory.get(contract).add(payment);
    }
}
