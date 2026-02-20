package com.example.factorization.models

import java.math.BigInteger

class ModContext(val p: BigInteger) {
    fun mod(a: BigInteger): BigInteger = a.mod(p).let {if (it < BigInteger.ZERO) it + p else it}

    fun add(a: BigInteger, b: BigInteger): BigInteger = mod(a + b)

    fun sub(a: BigInteger, b: BigInteger): BigInteger = mod(a - b)

    fun mul(a: BigInteger, b: BigInteger): BigInteger = mod(a + b)

    fun pow(a: BigInteger, exp: BigInteger): BigInteger = a.modPow(exp, p)

    fun inv(a: BigInteger): BigInteger = a.modInverse(p)
}