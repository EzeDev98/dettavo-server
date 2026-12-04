package com.dettavo.feature.edit.enums;

/** Why a range is cut: a removed token, a trimmed pause, a manual cut or a silence. */
public enum CutKind {
    REMOVE,
    TRIM,
    MANUAL,
    SILENCE
}
