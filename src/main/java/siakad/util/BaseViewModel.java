package siakad.util;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Induk semua ViewModel.
 *
 * Menyimpan satu pesan terakhir untuk ditampilkan di lblStatus, dan
 * memberi tahu View lewat PropertyChangeSupport tanpa perlu mengimpor
 * komponen Swing.
 *
 * Nama property yang dipakai:
 * - "items"   : daftar data berubah
 * - "message" : pesan status berubah
 */
public class BaseViewModel {

    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private String message = "";
    private boolean error = false;

    public void addPropertyChangeListener(PropertyChangeListener l) {
        pcs.addPropertyChangeListener(l);
    }

    public void removePropertyChangeListener(PropertyChangeListener l) {
        pcs.removePropertyChangeListener(l);
    }

    protected void firePropertyChange(String name, Object oldV, Object newV) {
        pcs.firePropertyChange(name, oldV, newV);
    }

    /**
     * Menyimpan pesan status lalu memberi tahu View.
     *
     * @param text  kalimat yang akan ditampilkan
     * @param error true kalau pesan ini kesalahan (teks merah)
     */
    protected void setMessage(String text, boolean error) {
        this.message = text;
        this.error = error;
        pcs.firePropertyChange("message", null, text);
    }

    public String getMessage() {
        return message;
    }

    public boolean isError() {
        return error;
    }
}
