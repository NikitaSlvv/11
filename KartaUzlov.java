public class KartaUzlov<T> {
    private static final int RAZMER_ALFAVITA = 65536;
    private T[] uzli;
    private int razmer;
    
    @SuppressWarnings("unchecked")
    public KartaUzlov() {
        uzli = (T[]) new Object[RAZMER_ALFAVITA];
        razmer = 0;
    }
    
    public void dobavit(char klyuch, T znachenie) {
        int index = (int) klyuch;
        if (uzli[index] == null) {
            razmer++;
        }
        uzli[index] = znachenie;
    }
    
    public T poluchit(char klyuch) {
        int index = (int) klyuch;
        return uzli[index];
    }
    
    public boolean soderzhitKlyuch(char klyuch) {
        int index = (int) klyuch;
        return uzli[index] != null;
    }
    
    public int razmer() {
        return razmer;
    }
    
    public boolean pustoy() {
        return razmer == 0;
    }
    
    public Spisok<Character> klyuchi() {
        Spisok<Character> klyuchi = new Spisok<>();
        for (int i = 0; i < RAZMER_ALFAVITA; i++) {
            if (uzli[i] != null) {
                klyuchi.dobavit((char) i);
            }
        }
        return klyuchi;
    }
    
    public void udalit(char klyuch) {
        int index = (int) klyuch;
        if (uzli[index] != null) {
            uzli[index] = null;
            razmer--;
        }
    }
    
    public void ochistit() {
        for (int i = 0; i < RAZMER_ALFAVITA; i++) {
            uzli[i] = null;
        }
        razmer = 0;
    }
}