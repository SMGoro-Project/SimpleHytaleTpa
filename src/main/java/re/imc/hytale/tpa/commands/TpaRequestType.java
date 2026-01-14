package re.imc.hytale.tpa.commands;

public enum TpaRequestType {
    TPA,
    TPAHERE;

    private final TpaRequestRepository repository = new TpaRequestRepository();

    public TpaRequestRepository getRepository() {
        return repository;
    }
}
