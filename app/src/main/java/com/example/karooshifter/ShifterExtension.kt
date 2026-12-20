package com.example.karooshifter

import io.hammerhead.karooext.extension.DataTypeImpl
import io.hammerhead.karooext.extension.KarooExtension
import io.hammerhead.karooext.internal.Emitter
import io.hammerhead.karooext.models.DataPoint
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.StreamState

class VirtualGearDataType(extension: String) : DataTypeImpl(extension, "virtual-gear") {
    override fun startStream(emitter: Emitter<StreamState>) {
        val listener: (Int, String) -> Unit = { gear, _ ->
            emitter.onNext(
                StreamState.Streaming(
                    DataPoint(
                        dataTypeId = dataTypeId,
                        values = mapOf(DataType.Field.SINGLE to gear.toDouble())
                    )
                )
            )
        }
        KickrController.addListener(listener)
        emitter.setCancellable { KickrController.removeListener(listener) }
    }
}

class ShifterExtension : KarooExtension("karoo-shifter", "1.0") {
    override val types: List<DataTypeImpl> by lazy {
        listOf(VirtualGearDataType(extension))
    }

    override fun onCreate() {
        super.onCreate()
        KickrController.connect(this)
    }

    override fun onBonusAction(actionId: String) {
        when (actionId) {
            "shift-up" -> KickrController.shift(this, +1)
            "shift-down" -> KickrController.shift(this, -1)
        }
    }
}
