package com.bloodlink.model;

/** Lifecycle of a hospital blood request. */
public enum RequestStatus {
    PENDING,
    APPROVED,
    REJECTED,
    FULFILLED,
    CLOSED,
    EXPIRED
}
