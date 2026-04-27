package payment;

/**
 * Enumerácia predstavujúca frekvenciu platieb poistného.
 * Definuje štyri možné frekvencie platieb, každá s príslušnou hodnotou v mesiacoch.
 * Používa sa v triedach ContractPaymentData a InsuranceCompany na správu platieb
 * poistného a výpočet ročného poistného.
 */
public enum PremiumPaymentFrequency {
    // Ročná platba - poistné sa platí raz za 12 mesiacov
    ANNUAL(12),

    // Polročná platba - poistné sa platí dvakrát ročne, každých 6 mesiacov
    SEMI_ANNUAL(6),

    // Štvrťročná platba - poistné sa platí štyrikrát ročne, každé 3 mesiace
    QUARTERLY(3),

    // Mesačná platba - poistné sa platí každý mesiac
    MONTHLY(1);

    // Hodnota v mesiacoch - určuje interval medzi platbami
    private final int valueInMonths;

    /**
     * Konštruktor pre enumeráciu PremiumPaymentFrequency.
     * @param valueInMonths interval v mesiacoch medzi platbami
     */
    private PremiumPaymentFrequency(int valueInMonths) {
        this.valueInMonths = valueInMonths;
    }

    /**
     * Vráti interval v mesiacoch medzi platbami.
     * @return počet mesiacov medzi platbami
     */
    public int getValueInMonths() {
        return valueInMonths;
    }
}
