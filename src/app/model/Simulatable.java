package app.model;

/**
 * Kontrak untuk objek yang dapat dihitung nilai proyeksinya pada suatu skenario.
 */
public interface Simulatable {
    double simulateValue(Scenario scenario);
}
