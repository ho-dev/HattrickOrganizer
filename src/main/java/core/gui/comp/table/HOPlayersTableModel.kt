package core.gui.comp.table

import core.gui.model.UserColumnController.ColumnModelId
import core.model.HOVerwaltung
import core.model.player.Player
import java.beans.PropertyChangeListener

abstract class HOPlayersTableModel(id: ColumnModelId, name: String) : HOTableModel(id, name) {
    companion object {
        val standardPlayerModel: PlayerModel = PlayerModel({ HOVerwaltung.instance().getModel().currentPlayers })
    }

    protected var protectedPlayerModel: PlayerModel? = null

    fun getPlayerModel(): PlayerModel {
        if (protectedPlayerModel == null) {
            protectedPlayerModel = standardPlayerModel
        }
        return protectedPlayerModel!!
    }

    fun getPlayers(): List<Player> {
        return getPlayerModel().players
    }

    fun getSelectedPlayer(): Player? {
        return getPlayerModel().selectedPlayer
    }

    fun setSelectedPlayer(player: Player) {
        getPlayerModel().selectedPlayer = player
    }

    fun refresh() {
        protectedPlayerModel?.refreshPlayers()
        initData()
    }

    fun addPropertyChangeListener(listener: PropertyChangeListener?) {
        getPlayerModel().addPropertyChangeListener(listener)
    }

    open fun getModelIndex(player: Player?): Int {
        return getPlayerModel().getModelIndex(player)
    }

    open fun getPlayer(i: Int): Player? {
        if (i >= 0 && i < getPlayerModel().players.size) {
            return getPlayerModel().players[i]
        }
        return null
    }
}
