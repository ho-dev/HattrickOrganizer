package core.gui.comp.table

import core.gui.model.UserColumnController.ColumnModelId
import core.model.HOVerwaltung
import core.model.player.Player
import java.beans.PropertyChangeListener
import java.beans.PropertyChangeSupport

abstract class HOPlayersTableModel(id: ColumnModelId, name: String) : HOTableModel(id, name) {

    var playerModel : PlayerModel? = null
        get() {
            if (field == null) {
                field = PlayerModel({ HOVerwaltung.instance().getModel().currentPlayers })
            }
            return field
        }


    fun refresh() {
        playerModel?.refreshPlayers()
        initData()
    }

}
