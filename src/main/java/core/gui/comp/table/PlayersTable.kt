package core.gui.comp.table

import core.model.player.Player
import java.beans.PropertyChangeEvent
import java.beans.PropertyChangeListener
import javax.swing.event.ListSelectionEvent

class PlayersTable @JvmOverloads constructor(tableModel: HOPlayersTableModel, fixedColumnsCount: Int = 1) :
    FixedColumnsTable(tableModel, fixedColumnsCount), PropertyChangeListener {

    private fun getPlayers() : List<Player>{
        val hoPlayersTableModel = this.model as HOPlayersTableModel
        return hoPlayersTableModel.getPlayers()
    }

    init {
        this.addListSelectionListener { _: ListSelectionEvent? ->
            if (enableListSelectionListener) {
                val hoPlayersTableModel = this.model as HOPlayersTableModel
                val selectedRow = this.getSelectedRow()
                if (selectedRow != -1) {
                    val modelIndex = this.convertRowIndexToModel(selectedRow)
                    val players = getPlayers()
                    if (modelIndex >= 0 && modelIndex < players.size) {
                        hoPlayersTableModel.setSelectedPlayer(players.get(modelIndex))
                    }
                }
            }
        }
        val hoPlayersTableModel = this.model as HOPlayersTableModel
        hoPlayersTableModel.addPropertyChangeListener(this)
    }

    fun getSelectedPlayers() : List<Player>{
        val players = mutableListOf<Player>()
        val allPLayers = getPlayers()
        for (viewRow in this.selectedRows){
            players.add(allPLayers.get(this.convertRowIndexToModel(viewRow)))
        }
        return players
    }

    private var enableListSelectionListener : Boolean = true

    fun selectPlayer(player: Player?, fireEvent : Boolean = true) {
        val tableModel = this.getModel() as HOPlayersTableModel
        val modelIndex = tableModel.getModelIndex(player)
        if (modelIndex >= 0) {
            val viewIndex = this.convertRowIndexToView(modelIndex)
            if (!this.isRowSelected(viewIndex)) {
                enableListSelectionListener = fireEvent
                this.setRowSelectionInterval(viewIndex, viewIndex)
                enableListSelectionListener = true
            }
        }
    }
    override fun propertyChange(evt: PropertyChangeEvent?) {
        selectPlayer(evt?.newValue as Player?, false)
    }

    fun refresh() {
        val tableModel = this.getModel() as HOPlayersTableModel
        val selected = tableModel.getSelectedPlayer()
        tableModel.refresh()
        this.selectPlayer(selected, false)
    }
}
