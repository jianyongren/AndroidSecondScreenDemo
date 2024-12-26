package me.rjy.second.screen.demo

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

val coroutineMain = CoroutineScope(SupervisorJob() + Dispatchers.Main)