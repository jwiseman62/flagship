package com.flagship.flag;

/** A flag's key and whether it's on, in one environment. Used by the SDK endpoint. */
public record FlagState(String key, Boolean enabled) {}