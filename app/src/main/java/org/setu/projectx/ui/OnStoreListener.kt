package org.setu.projectx.ui

import org.setu.projectx.models.TechStore

interface OnStoreListener {
    fun onStoreClick(store: TechStore)
    fun onStoreLongClick(store: TechStore): Boolean
}
