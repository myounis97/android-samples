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
package com.example.mapcolorscheme19

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.MapColorScheme

/**
 * Repro for issue tracker 596591165 / 596817937 on play-services-maps 19.2.0.
 *
 * 1. Put the device in dark theme and tap one of the three buttons. The status line shows
 *    getMapColorScheme() at onMapReady: on maps_core 264320701 the no-options fragment reports
 *    2 (FOLLOW_SYSTEM) and renders dark; both fragments with an options object report 0 (LIGHT).
 * 2. With "Call setMapColorScheme(LIGHT) in onMapReady" checked, a no-options map turns light.
 *    Switch the dark theme off and on: this activity has no configChanges, so it is recreated.
 *    The restored fragment creates a new GoogleMap. With "Call getMapAsync again" unchecked (what
 *    the app in 596817937 does), nothing re-applies LIGHT and the new map follows the system.
 *    "Read getMapColorScheme()" then shows 2 for the new map.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private lateinit var applyLight: CheckBox
    private lateinit var reattach: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        applyLight = findViewById(R.id.apply_light)
        reattach = findViewById(R.id.reattach)

        findViewById<android.view.View>(R.id.no_options).setOnClickListener {
            showMap("newInstance()", SupportMapFragment.newInstance())
        }
        findViewById<android.view.View>(R.id.empty_options).setOnClickListener {
            showMap("newInstance(GoogleMapOptions())", SupportMapFragment.newInstance(GoogleMapOptions()))
        }
        findViewById<android.view.View>(R.id.light_options).setOnClickListener {
            showMap(
                "newInstance(GoogleMapOptions().mapColorScheme(LIGHT))",
                SupportMapFragment.newInstance(GoogleMapOptions().mapColorScheme(MapColorScheme.LIGHT)),
            )
        }
        findViewById<android.view.View>(R.id.read_scheme).setOnClickListener {
            currentFragment()?.getMapAsync { report("read now", it) } ?: report("no map", null)
        }

        val restored = currentFragment()
        if (savedInstanceState != null && restored != null) {
            // Checkbox state is restored after onCreate, so read it from the saved bundle here.
            if (savedInstanceState.getBoolean(KEY_REATTACH)) {
                restored.getMapAsync { onMapReady("after recreation (re-attached)", it) }
            } else {
                report("activity recreated, getMapAsync not called again", null)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_REATTACH, reattach.isChecked)
    }

    private fun currentFragment() =
        supportFragmentManager.findFragmentById(R.id.map_container) as? SupportMapFragment

    private fun showMap(label: String, fragment: SupportMapFragment) {
        supportFragmentManager.beginTransaction().replace(R.id.map_container, fragment).commitNow()
        fragment.getMapAsync { onMapReady(label, it) }
    }

    private fun onMapReady(label: String, map: GoogleMap) {
        report("$label, onMapReady", map)
        if (applyLight.isChecked) {
            map.setMapColorScheme(MapColorScheme.LIGHT)
            report("after setMapColorScheme(LIGHT)", map)
        }
    }

    private fun report(event: String, map: GoogleMap?) {
        val night = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val line = "$event: night=$night" +
            (map?.let { " map=${System.identityHashCode(it)} mapColorScheme=${it.mapColorScheme}" } ?: "")
        Log.i(TAG, line)
        status.text = line
    }

    private companion object {
        const val TAG = "MapColorScheme19"
        const val KEY_REATTACH = "reattach"
    }
}
