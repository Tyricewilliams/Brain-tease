package com.example.braintease.data

import com.example.braintease.R
import com.example.braintease.model.Picture

/** Picture 1 unlocks at 10 wins, picture 2 at 20, and so on. */
class Datasource {
    fun loadPictures(): List<Picture> = listOf(
        Picture(R.string.picture_sun, R.drawable.pic_sun),
        Picture(R.string.picture_mountain, R.drawable.pic_mountain),
        Picture(R.string.picture_tree, R.drawable.pic_tree),
        Picture(R.string.picture_boat, R.drawable.pic_boat),
        Picture(R.string.picture_moon, R.drawable.pic_moon),
        Picture(R.string.picture_house, R.drawable.pic_house)
    )
}
