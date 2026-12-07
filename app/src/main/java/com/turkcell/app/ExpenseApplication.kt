package com.turkcell.app

import android.app.Application
import com.turkcell.app.di.AppContainer

class ExpenseApplication : Application() {

    val container: AppContainer = AppContainer()
}
