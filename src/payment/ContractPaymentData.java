package payment;

import java.time.LocalDateTime;

/**
 * Trieda ContractPaymentData uchovava platobne udaje poistnej zmluvy.
 * Obsahuje informacie o vyske poistneho, frekvencii platieb, datume nasledujucej platby
 * a aktualnom nedoplatku na zmluve.
 */
public class ContractPaymentData {
    // Vyska poistneho - suma, ktoru je potrebne zaplatit za jedno platobne obdobie
    private int premium;

    // Frekvencia platieb - ako casto sa ma platit (rocne, polrocne, stvrtrocne, mesacne)
    private PremiumPaymentFrequency premiumPaymentFrequency;

    // Datum a cas nasledujucej platby
    private LocalDateTime nextPaymentTime;

    // Aktualna hodnota nedoplatku alebo preplatku na zmluve
    // - Kladna hodnota znamena nedoplatok (klient dlhuje poistovatelu)
    // - Zaporna hodnota znamena preplatok (klient zaplatil viac, nez mal)
    // - Nulova hodnota znamena, ze zmluva je plne uhradena
    private int outstandingBalance;


    /**
     * Konštruktor pre ContractPaymentData
     *
     * @param premium suma za platobné obdobie (musí byť kladná)
     * @param premiumPaymentFrequency frekvencia platieb (nesmie byť null)
     * @param nextPaymentTime čas nasledujúcej platby (nesmie byť null)
     * @param outstandingBalance počiatočný nedoplatok
     * @throws IllegalArgumentException ak nie sú splnené obmedzenia
     */
    public ContractPaymentData(int premium, PremiumPaymentFrequency premiumPaymentFrequency,
                               LocalDateTime nextPaymentTime, int outstandingBalance) {
        // Validacia vstupnych parametrov
        if (premium <= 0) {
            throw new IllegalArgumentException("Premium musí byť kladné číslo");
        }
        if (premiumPaymentFrequency == null) {
            throw new IllegalArgumentException("Frekvencia platieb nemôže byť null");
        }
        if (nextPaymentTime == null) {
            throw new IllegalArgumentException("Čas nasledujúcej platby nemôže byť null");
        }

        // Inicializacia atributov
        this.premium = premium;
        this.premiumPaymentFrequency = premiumPaymentFrequency;
        this.nextPaymentTime = nextPaymentTime;
        this.outstandingBalance = outstandingBalance;
    }

    /**
     * @return výška poistného
     */
    public int getPremium() {
        return premium;
    }

    /**
     * Nastavuje novú výšku poistného
     *
     * @param premium nová výška poistného (musí byť kladná)
     * @throws IllegalArgumentException ak premium nie je kladné
     */
    public void setPremium(int premium) {
        // Validacia novej hodnoty
        if (premium <= 0) {
            throw new IllegalArgumentException("Premium musí byť kladné číslo");
        }
        this.premium = premium;
    }

    /**
     * @return frekvencia platieb poistného
     */
    public PremiumPaymentFrequency getPremiumPaymentFrequency() {
        return premiumPaymentFrequency;
    }

    /**
     * Nastavuje novú frekvenciu platieb
     *
     * @param premiumPaymentFrequency nová frekvencia (nesmie byť null)
     * @throws IllegalArgumentException ak premiumPaymentFrequency je null
     */
    public void setPremiumPaymentFrequency(PremiumPaymentFrequency premiumPaymentFrequency) {
        // Validacia novej hodnoty
        if (premiumPaymentFrequency == null) {
            throw new IllegalArgumentException("Frekvencia platieb nemôže byť null");
        }
        this.premiumPaymentFrequency = premiumPaymentFrequency;
    }

    /**
     * @return čas nasledujúcej platby
     */
    public LocalDateTime getNextPaymentTime() {
        return nextPaymentTime;
    }

    /**
     * @return nedoplatok
     */
    public int getOutstandingBalance() {
        return outstandingBalance;
    }

    /**
     * Nastavuje nový nedoplatok
     * Moze byt kladny (nedoplatok), nulovy (uhradene) alebo zaporny (preplatok)
     *
     * @param outstandingBalance nový nedoplatok
     */
    public void setOutstandingBalance(int outstandingBalance) {
        this.outstandingBalance = outstandingBalance;
    }

    /**
     * Aktualizuje čas nasledujúcej platby pripočítaním mesiacov podľa frekvencie platieb
     * Napr. ak je frekvencia stvrtrocna, pripocita 3 mesiace
     */
    public void updateNextPaymentTime() {
        this.nextPaymentTime = this.nextPaymentTime.plusMonths(premiumPaymentFrequency.getValueInMonths());
    }
}
