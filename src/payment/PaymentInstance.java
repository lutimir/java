package payment;

import java.time.LocalDateTime;

/**
 * Trieda PaymentInstance reprezentuje záznam o jednej platbe v poisťovacom systéme.
 * Uchováva informácie o čase vykonania platby a zaplatenej sume.
 * Implementuje rozhranie Comparable pre umožnenie zoradenia platieb podľa času.
 */
public class PaymentInstance implements Comparable<PaymentInstance> {
    // Čas vykonania platby - po nastavení sa nemôže meniť (immutable)
    private final LocalDateTime paymentTime;

    // Suma platby v peňažných jednotkách - po nastavení sa nemôže meniť
    private final int paymentAmount;

    /**
     * Konštruktor pre vytvorenie záznamu o platbe
     *
     * @param paymentTime čas platby - nesmie byť null
     * @param paymentAmount suma platby - musí byť kladná
     * @throws IllegalArgumentException ak nie sú splnené obmedzenia
     */
    public PaymentInstance(LocalDateTime paymentTime, int paymentAmount) {
        // Kontrola, či je čas platby špecifikovaný
        if (paymentTime == null) {
            throw new IllegalArgumentException("Čas platby nemôže byť null");
        }
        // Kontrola, či je suma platby kladná
        if (paymentAmount <= 0) {
            throw new IllegalArgumentException("Suma platby musí byť kladná");
        }

        // Inicializácia atribútov - po nastavení už budú nemeniteľné (final)
        this.paymentTime = paymentTime;
        this.paymentAmount = paymentAmount;
    }

    /**
     * @return čas platby
     */
    public LocalDateTime getPaymentTime() {
        return paymentTime;
    }

    /**
     * @return suma platby
     */
    public int getPaymentAmount() {
        return paymentAmount;
    }

    /**
     * Porovnáva platby podľa času ich realizácie
     * Používa sa pre zoradenie platieb od najstaršej po najnovšiu
     *
     * @param other iná inštancia platby na porovnanie
     * @return záporné číslo, ak je táto platba staršia než other,
     *         kladné číslo, ak je táto platba novšia než other,
     *         nula, ak sa platby udiali v rovnakom čase
     */
    @Override
    public int compareTo(PaymentInstance other) {
        return this.paymentTime.compareTo(other.paymentTime);
    }
}
