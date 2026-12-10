# Player: Clayton Kershaw (2008-2025)
# Team: Los Angeles Dodgers (2008-2025)
LOAD_ER $t0, 804
LOAD_OUTS $t1, 8566

CALC_ERA $s0, $t0, $t1

DISPLAY_ERA $s0

RESET_STATS
NEWLINE

END