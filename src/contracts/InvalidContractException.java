package contracts;

/**
 * Vynimka, ktora je vyhodena, ked sa operacia pokusi pracovat s neplatnou zmluvou.
 * Napriklad, ked je zmluva neaktivna alebo nepatri poistovatelovi.
 */
public class InvalidContractException extends RuntimeException {

    /**
     * Vytvori novu vynimku s predvolenou spravou.
     */
    public InvalidContractException() {
        super("Neplatna zmluva");
    }

    /**
     * Vytvori novu vynimku so zadanou spravou.
     *
     * @param message sprava s detailmi o probleme
     */
    public InvalidContractException(String message) {
        super(message);
    }
}
