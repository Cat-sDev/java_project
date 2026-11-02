package application.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Période semi-ouverte [debut, finExcl) utilisée pour toutes les analyses.
 * La période précédente couvre la même durée et se termine juste avant le début
 * de celle-ci, ce qui permet une comparaison à durée égale.
 */
public record PeriodeStatistique(LocalDate debut, LocalDate finExcl) {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PeriodeStatistique {
        if (debut == null || finExcl == null) {
            throw new IllegalArgumentException("Les bornes de la période sont obligatoires.");
        }
        if (!finExcl.isAfter(debut)) {
            throw new IllegalArgumentException("La fin de la période doit être postérieure au début.");
        }
    }

    public int nombreJours() {
        return (int) ChronoUnit.DAYS.between(debut, finExcl);
    }

    public PeriodeStatistique precedente() {
        return new PeriodeStatistique(debut.minusDays(nombreJours()), debut);
    }

    public String libelle() {
        return "du " + FORMAT_DATE.format(debut) + " au " + FORMAT_DATE.format(finExcl.minusDays(1));
    }
}
