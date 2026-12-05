package core.gui.comp.table

import core.gui.model.UserColumnController.ColumnModelId
import core.model.HOVerwaltung
import core.model.player.Player
import java.beans.PropertyChangeListener
import java.beans.PropertyChangeSupport

abstract class HOPlayersTableModel(id: ColumnModelId, name: String) : HOTableModel(id, name) {

    // TODO: PropertyChangeSupport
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
            val rowIndex = table!!.selectedRow
            if (rowIndex >= 0 && rowIndex < this.rowCount) {
                return players[table!!.convertRowIndexToModel(rowIndex)]
            }
            return null
        }
        set(player) {
            if (player != field) {
                val oldSelection = field
                field = player
                firePropertyChanged(oldSelection, player)
            }
        }


//    private var selectedPlayer: Player? = null

//    fun setSelectedPlayer(player: Player?){
//        if ( player != selectedPlayer){
//            val oldSelection = selectedPlayer
//            selectedPlayer = player
//            firePropertyChanged(oldSelection, player)
//        }
//    }
//
//    fun getSelectedPlayer() : Player?{
//        return selectedPlayer
//    }

    fun refresh() {
        refreshPlayers()
        initData()
    }

    open fun refreshPlayers(){
        players = HOVerwaltung.instance().model.currentPlayers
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

    var players: List<Player> = HOVerwaltung.instance().getModel().currentPlayers

}
