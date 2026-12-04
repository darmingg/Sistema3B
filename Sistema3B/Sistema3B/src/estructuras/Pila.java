package estructuras;
import java.util.Iterator;
import java.util.NoSuchElementException;

/*TDA Pila, se utilizo para el historial de ventas:
 la venta más reciente queda en el tope]*/
public class Pila<T> implements Iterable<T> {
    private Nodo<T> tope;
    private int tamano;

    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(tope);
        tope = nuevo;
        tamano++;
    }

    public T desapilar() {
        if (estaVacia()) throw new NoSuchElementException("La pila esta vacia");
        T dato = tope.getDato();
        tope = tope.getSiguiente();
        tamano--;
        return dato;
    }

    public T verTope() {
        if (estaVacia()) throw new NoSuchElementException("La pila esta vaca");
        return tope.getDato();
    }

    public boolean estaVacia() { return tope == null; }

    public int tamano() { return tamano; }

    /*Recorre desde el tope mas reciente hasta el fondo*/
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = tope;

            @Override
            public boolean hasNext() { return actual != null; }

            @Override
            public T next() {
                if (actual == null) throw new NoSuchElementException();
                T dato = actual.getDato();
                actual = actual.getSiguiente();
                return dato;
            }
        };
    }
}
