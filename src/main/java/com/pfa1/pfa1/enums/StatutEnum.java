package com.pfa1.pfa1.enums;

public enum StatutEnum {
    EN_ATTENTE,   // Le collaborateur vient de soumettre la demande
    VALIDEE,      // Le réceptionniste ou responsable a validé
    REFUSEE,      // La demande est rejetée (manque de place, etc.)
    ANNULEE,      // Le collaborateur a annulé sa propre demande
    EN_COURS      // La formation/l'hébergement a commencé
}