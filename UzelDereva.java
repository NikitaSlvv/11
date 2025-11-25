public class UzelDereva {
    KartaUzlov<UzelDereva> deti;
    boolean konecSlova;
    int schetchikSlov;
    
    public UzelDereva() {
        this.deti = new KartaUzlov<>();
        this.konecSlova = false;
        this.schetchikSlov = 0;
    }
    
    public boolean imeetDetei() {
        return !deti.pustoy();
    }
    
    public int kolichestvoDetei() {
        return deti.razmer();
    }
}