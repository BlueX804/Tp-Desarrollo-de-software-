package com.capitalhumano.candidato.csv;

import java.io.InputStream;
import java.util.List;

public interface LectorCandidatos {
    List<FilaCandidato> leer(InputStream archivo);
}
