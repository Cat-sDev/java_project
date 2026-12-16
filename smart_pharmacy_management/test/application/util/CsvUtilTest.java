package application.util;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvUtilTest {

    private String ecrireEtLire(String[]... lignes) throws IOException {
        Path fichier = Files.createTempFile("csvutil-test", ".csv");
        try {
            CsvUtil.ecrire(fichier, List.of(lignes));
            return Files.readString(fichier, StandardCharsets.UTF_8);
        } finally {
            Files.deleteIfExists(fichier);
        }
    }

    @Test
    void ecritBomSeparateurEtFinsDeLigne() throws IOException {
        String contenu = ecrireEtLire(new String[]{"a", "b"}, new String[]{"c", "d"});
        assertEquals("\uFEFFa;b\r\nc;d\r\n", contenu);
    }

    @Test
    void ligneVideEcritUneLigneVide() throws IOException {
        String contenu = ecrireEtLire(new String[]{"a"}, new String[]{});
        assertEquals("\uFEFFa\r\n\r\n", contenu);
    }

    @Test
    void nullDevientCelluleVide() throws IOException {
        String contenu = ecrireEtLire(new String[]{null, "x"});
        assertEquals("\uFEFF;x\r\n", contenu);
    }

    @Test
    void echappeSeparateurGuillemetsEtSautsDeLigne() throws IOException {
        String contenu = ecrireEtLire(new String[]{
                "a;b", "c\"d", "e\nf", "g\rh"});
        assertEquals("\uFEFF\"a;b\";\"c\"\"d\";\"e\nf\";\"g\rh\"\r\n", contenu);
    }

    @Test
    void neutraliseLesFormulesDangereuses() throws IOException {
        String contenu = ecrireEtLire(new String[]{
                "=SOMME(A1:A2)", "+1+1", "-1+1", "@SUM(A1)"});
        assertEquals("\uFEFF'=SOMME(A1:A2);'+1+1;'-1+1;'@SUM(A1)\r\n", contenu);
    }

    @Test
    void neutraliseFormulePrecedeeDEspacesOuDeTabulation() throws IOException {
        String contenu = ecrireEtLire(new String[]{" =1+1", "\t=1+1"});
        assertEquals("\uFEFF' =1+1;'\t=1+1\r\n", contenu);
    }

    @Test
    void neutraliseRetourChariotInitialEtLeMetEntreGuillemets() throws IOException {
        String contenu = ecrireEtLire(new String[]{"\r=1+1"});
        assertEquals("\uFEFF\"'\r=1+1\"\r\n", contenu);
    }

    @Test
    void texteOrdinaireResteInchange() throws IOException {
        String contenu = ecrireEtLire(new String[]{"Paracétamol", "12,50", "'déjà"});
        assertEquals("\uFEFFParacétamol;12,50;'déjà\r\n", contenu);
    }

    @Test
    void nombreUtiliseLaVirguleFrancaise() {
        assertEquals("1234,50", CsvUtil.nombre(1234.5));
        assertEquals("-3,20", CsvUtil.nombre(-3.2));
        assertEquals("0,00", CsvUtil.nombre(0));
    }

    @Test
    void nombreResteUneValeurNumeriqueSansEspace() {
        // Pas de séparateur de milliers : Excel garde une cellule numérique.
        assertTrue(CsvUtil.nombre(1234567.89).matches("\\d+,\\d{2}"));
    }
}
