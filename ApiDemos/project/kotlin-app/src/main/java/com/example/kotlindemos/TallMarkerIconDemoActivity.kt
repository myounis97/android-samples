/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.kotlindemos

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.example.common_ui.R
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Reproduces markers that are not drawn when their icon is tall.
 *
 * The marker is a plain magenta rectangle over Sydney and should be visible at all times. There
 * are two ways to make it disappear. For each, open the demo and wait until the map has loaded:
 * 1. Tap "Change icon": the marker's 298 px tall icon is replaced by a 400 px tall one.
 * 2. Tap "New map": the map is replaced by a new one, whose marker has the 400 px tall icon from
 *    the start.
 *
 * Seen on a Samsung Galaxy A36 (SM-A366B, 1080 x 2340 px, 450 dpi), Android 17, Google Play
 * services 26.46.33, Maps SDK 20.1.0: missing 20 of 20 times after "Change icon" and 10 of 20
 * times after "New map". With [TALL_ICON] set to 256, or with a map style that hides all labels, it
 * was never missing. The map has to fill the screen: on a smaller one, with fewer labels, the
 * marker was there.
 */
class TallMarkerIconDemoActivity : SamplesBaseActivity() {
    private var marker: Marker? = null
    private var iconHeight = SHORT_ICON

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tall_marker_icon_demo)
        applyInsets(findViewById(R.id.map_container))

        findViewById<Button>(R.id.change_icon).setOnClickListener {
            showIconHeight(if (iconHeight == SHORT_ICON) TALL_ICON else SHORT_ICON)
            marker?.setIcon(icon(iconHeight))
        }
        findViewById<Button>(R.id.new_map).setOnClickListener {
            showIconHeight(TALL_ICON)
            showNewMap()
        }
        showIconHeight(SHORT_ICON)
        showNewMap()
    }

    private fun showNewMap() {
        marker = null
        val camera = CameraPosition.fromLatLngZoom(SYDNEY, ZOOM)
        val mapFragment = SupportMapFragment.newInstance(GoogleMapOptions().camera(camera))
        supportFragmentManager.beginTransaction().replace(R.id.map, mapFragment).commit()
        mapFragment.getMapAsync { map ->
            marker = map.addMarker(MarkerOptions().position(SYDNEY).icon(icon(iconHeight)))
        }
    }

    private fun showIconHeight(height: Int) {
        iconHeight = height
        findViewById<TextView>(R.id.icon_height).text = getString(R.string.tall_marker_icon_height, height)
    }

    private fun icon(height: Int): BitmapDescriptor {
        val bitmap = Bitmap.createBitmap(ICON_WIDTH, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.MAGENTA)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    private companion object {
        val SYDNEY = LatLng(-33.87365, 151.20689)
        const val ZOOM = 13f

        // Sizes in pixels.
        const val ICON_WIDTH = 300
        const val SHORT_ICON = 298
        const val TALL_ICON = 400
    }
}
