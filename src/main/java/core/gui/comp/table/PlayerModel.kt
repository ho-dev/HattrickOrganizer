package core.gui.comp.table

import core.model.player.Player
import java.beans.PropertyChangeListener
import java.beans.PropertyChangeSupport

open class PlayerModel(val operation: ()->List<Player>) {
    private val propertyChangeSupport : PropertyChangeSupport = PropertyChangeSupport(this)

    fun addPropertyChangeListener(listener: PropertyChangeListener?) {
        propertyChangeSupport.addPropertyChangeListener(listener)
    }

    fun removePropertyChangeListener(listener: PropertyChangeListener?) {
        propertyChangeSupport.removePropertyChangeListener(listener)
    }

    fun firePropertyChanged(oldSelection: Player?, newSelection: Player?){
        propertyChangeSupport.firePropertyChange("SelectedPlayer", oldSelection, newSelection)
    }

    var selectedPlayer: Player? = null
        get() {
            return field
        }
        set(player) {
            if (player != field) {
                val oldSelection = field
                field = player
                firePropertyChanged(oldSelection, player)
            }
        }

    open fun refreshPlayers(){
        players = operation()
    }

    open fun getModelIndex(player: Player?) : Int {
        return players.indexOf(player)
    }

    open fun getPlayer(index : Int) : Player?{
        if (index > -1 && index < players.size) {
            return players[index]
        }
        return null
    }

    var players: List<Player> = operation()
}
