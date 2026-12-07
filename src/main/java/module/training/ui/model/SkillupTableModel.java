package module.training.ui.model;

import core.constants.player.PlayerAbility;
import core.gui.comp.entry.ColorLabelEntry;
import core.gui.comp.entry.IHOTableCellEntry;
import core.gui.comp.table.HOPlayersTableModel;
import core.gui.comp.table.HOTableModel;
import core.gui.model.UserColumnController;
import core.model.HOVerwaltung;
import module.training.PlayerSkillChange;
import module.training.Skills;
import module.training.ui.TrainingLegendPanel;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SkillupTableModel extends HOTableModel {

    private static int nextId=0;
    private TrainingModel trainingModel;

	public SkillupTableModel(UserColumnController.@NotNull ColumnModelId id) {
		super(id, "ls.module.training.skillUps");
		var newColumns = new ArrayList<>(List.of(
				new TrainingColumn(nextId++, "ls.player.skill", 150) {
					@Override
					public IHOTableCellEntry getTableEntry(PlayerSkillChange entry) {
						var skillChange = entry.getSkillChange();
						var text = skillChange.getType().getLanguageString() + ":  " + PlayerAbility.getNameForSkill(skillChange.getValue(), true);
						var ret = new ColorLabelEntry(entry.getSkillChange().getType().toInt(), text, getForegroundColor(entry), ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
						ret.setToolTipText(entry.getSkillChange().getDate().toLocalDateTime());
						ret.setIcon(TrainingLegendPanel.getSkillupTypeIcon(entry.getSkillChange().getType(), entry.getSkillChange().getChange()));
						return ret;
					}
				},
				new TrainingColumn(nextId++, "Week", 50) {
					@Override
					public IHOTableCellEntry getTableEntry(PlayerSkillChange entry) {
						var date = entry.getSkillChange().getDate();
						var htWeek = date.toLocalHTWeek();
                        var ret = new ColorLabelEntry(htWeek.weeksSinceLeagueStart(), String.valueOf(htWeek.week()), getForegroundColor(entry), ColorLabelEntry.BG_STANDARD, SwingConstants.RIGHT);
						ret.setToolTipText(entry.getSkillChange().getDate().toLocalDateTime());
						return ret;
					}
				},
				new TrainingColumn(nextId++, "Season", 50) {
					@Override
					public IHOTableCellEntry getTableEntry(PlayerSkillChange entry) {
						var date = entry.getSkillChange().getDate();
						var htWeek = date.toLocalHTWeek();
						var ret = new ColorLabelEntry(htWeek.weeksSinceLeagueStart(), String.valueOf(htWeek.season()), getForegroundColor(entry), ColorLabelEntry.BG_STANDARD, SwingConstants.RIGHT);
						ret.setToolTipText(entry.getSkillChange().getDate().toLocalDateTime());
						return ret;

					}
				},
				new TrainingColumn(nextId++, "ls.player.age", 50) {
					@Override
					public IHOTableCellEntry getTableEntry(PlayerSkillChange entry) {
						var date = entry.getSkillChange().getDate();
						var htWeek = date.toLocalHTWeek();
						var ret = new ColorLabelEntry(htWeek.weeksSinceLeagueStart(), entry.getPlayer().getAgeWithDaysAsString(date), getForegroundColor(entry), ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
						ret.setToolTipText(entry.getSkillChange().getDate().toLocalDateTime());
						return ret;

					}
				}
		)).toArray(new TrainingColumn[0]);
        setColumns(newColumns);
	}

	private Color getForegroundColor(PlayerSkillChange entry) {
		if (entry.getSkillChange().getDate().isAfter(HOVerwaltung.instance().getModel().getBasics().getDatum()) ) {
			return Skills.getSkillColor(entry.getSkillChange().getType());
		}
		return Color.BLACK;
	}

	public void setTrainingModel(TrainingModel data, HOPlayersTableModel hoPlayersTableModel) {
		this.trainingModel = data;
		initData();
	}

	@Override
	protected void initData() {
        ArrayList<PlayerSkillChange> skillChanges = new ArrayList<>();
        var hoPlayersTableModel = UserColumnController.instance().getPlayerOverviewModel();
        var selectedPlayer = hoPlayersTableModel.getSelectedPlayer();
        if (selectedPlayer != null) {
            for (var skillUp : this.trainingModel.getSkillupManager().getTrainedSkillChanges()) {
                skillChanges.add(new PlayerSkillChange(selectedPlayer, skillUp));
            }
            for (var skillUp : this.trainingModel.getFutureTrainingManager().getFutureSkillChanges()) {
                skillChanges.add(new PlayerSkillChange(selectedPlayer, skillUp));
            }
            Collections.reverse(skillChanges);
        }

        m_clData = new Object[skillChanges.size()][getDisplayedColumns().length];
        int rownum = 0;
        for (var skillChange : skillChanges) {
            int colnum = 0;
            for (var col : getDisplayedColumns()) {
                m_clData[rownum][colnum] = ((TrainingColumn) col).getTableEntry(skillChange);
                colnum++;
            }
            rownum++;
        }
        fireTableDataChanged();
    }
}
