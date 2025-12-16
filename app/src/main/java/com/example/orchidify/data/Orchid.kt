package com.example.orchidify.data

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize


@Parcelize
data class Orchid(
    val id: Int,
    val name: String,
    val description: String,
    val karakteristik: String,
    val imageUrl: Int,
    val scientificName: String? = null
) : Parcelable