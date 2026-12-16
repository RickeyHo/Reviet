package org.reviet

import android.app.Application

class RevietApplication: Application() {

    lateinit var container: ApplicationContainer

    override fun onCreate() {

        super.onCreate()

        container = ApplicationContainer(this.applicationContext)


    }


}