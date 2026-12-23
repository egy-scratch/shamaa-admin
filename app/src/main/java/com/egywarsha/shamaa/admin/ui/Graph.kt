package com.egywarsha.shamaa.admin.ui

import android.content.Context
import com.egywarsha.shamaa.admin.core.Http
import com.egywarsha.shamaa.admin.core.SessionStore
import com.egywarsha.shamaa.admin.data.Repo

object Graph {
    lateinit var store: SessionStore
        private set
    lateinit var repo: Repo
        private set
    lateinit var app: AppVm
        private set

    fun init(context: Context) {
        if (::repo.isInitialized) return
        store = SessionStore(context.applicationContext)
        repo = Repo(Http(), store)
        app = AppVm(repo)
    }
}
