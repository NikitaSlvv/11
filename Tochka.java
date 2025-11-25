public class Tochka {
    public int x;
    public int y;
    
    public Tochka(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tochka tochka = (Tochka) obj;
        return x == tochka.x && y == tochka.y;
    }
    
    @Override
    public int hashCode() {
        return 31 * x + y;
    }
    
    @Override
    public String toString() {
        return "Tochka{" + "x=" + x + ", y=" + y + '}';
    }
}