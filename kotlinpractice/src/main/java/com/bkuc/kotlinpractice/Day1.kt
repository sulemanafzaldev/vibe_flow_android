package com.bkuc.kotlinpractice

fun main() {

    var a = 5
    var b = 2
    var c = 32
    var d = 12
    println(a / b)
    println((a+c)/b *d)

    a += b // a+b 7
    b *= 2 // bx2  4
    a -= b //a-b   3
    b +=a // b+a   7
    println(a)
    println(b)

        var aa = 12
        var bb = 4

        aa -= bb //8
        bb += aa //12
        aa *= 2 //16
        bb += aa // 28
        aa -= 3  //13

        println(aa)
        println(bb)
    }