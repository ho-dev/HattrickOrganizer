package module.halloffame;

import core.gui.comp.entry.ColorLabelEntry;
import core.gui.comp.entry.IHOTableCellEntry;
import core.gui.comp.table.HOPlayersTableModel;
import core.gui.comp.table.PlayerModel;
import core.gui.model.UserColumnController;
import core.gui.theme.ImageUtilities;
import core.model.HOVerwaltung;
import core.util.HODateTime;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HallOfFameTableModel extends HOPlayersTableModel {
    public HallOfFameTableModel(UserColumnController.ColumnModelId columnModelId) {
        super(columnModelId, "ls.hof");
        var playerModel = new PlayerModel(() -> HOVerwaltung.instance().getModel().getNationalProspectPlayers());
        setProtectedPlayerModel(playerModel);

        var newColumns = new ArrayList<>(List.of(
            new HallOfFameColumn("ls.player.name") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(player.getFullName(), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }

                @Override
                public boolean canBeDisabled() {
                    return false;
                }
            },
            new HallOfFameColumn("ls.player.age") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(player.getAge(), String.valueOf(player.getAge()), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.player.nationality") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(ImageUtilities.getCountryFlagIcon(player.getCountryId()), player.getCountryId(), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.CENTER);
                }
            },
            new HallOfFameColumn("ImTeamSeit") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(HODateTime.toEpochSecond(player.getArrivalDate()), HODateTime.toLocalDateTime(player.getArrivalDate()), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.hof.arrival") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(HODateTime.toEpochSecond(player.getHofDate()), HODateTime.toLocalDateTime(player.getHofDate()), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.hof.experttype") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(player.getExpertType(), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.hof.extrainer.from") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(player.getTrainerFrom(), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.hof.extrainer.to") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(player.getTrainerTo(), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.hof.extrainer.duration") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    String str;
                    var duration = player.getTrainerDuration();
                    if (duration != null) str = duration.toString();
                    else str = "";
                    return new ColorLabelEntry(str, ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.player.matchescurrentteam") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    var currentTeamMatches = player.getCurrentTeamMatches();
                    String txt;
                    if (currentTeamMatches != null) {
                        txt = String.valueOf(currentTeamMatches);
                    } else {
                        currentTeamMatches = 0;
                        txt = "";
                    }
                    return new ColorLabelEntry(currentTeamMatches, txt, ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.player.team_goals") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    return new ColorLabelEntry(player.getCurrentTeamGoals(), String.valueOf(player.getCurrentTeamGoals()), ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.player.career_assists.long") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    final var sortValue = Optional.ofNullable(player.getCareerAssists()).orElse(0);
                    final var displayText = Optional.ofNullable(player.getCareerAssists()).map(String::valueOf).orElse(StringUtils.EMPTY);
                    return new ColorLabelEntry(sortValue, displayText, ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            },
            new HallOfFameColumn("ls.player.assists_current_team.long") {
                @Override
                public IHOTableCellEntry getTableEntry(HallOfFamePlayer player) {
                    final var sortValue = Optional.ofNullable(player.getAssistsCurrentTeam()).orElse(0);
                    final var displayText = Optional.ofNullable(player.getAssistsCurrentTeam()).map(String::valueOf).orElse(StringUtils.EMPTY);
                    return new ColorLabelEntry(sortValue, displayText, ColorLabelEntry.FG_STANDARD, ColorLabelEntry.BG_STANDARD, SwingConstants.LEFT);
                }
            }
        )).toArray(new HallOfFameColumn[0]);
        setColumns(newColumns);
    }

    @Override
    protected void initData() {
        var players = this.getPlayers();
        m_clData = new Object[players.size()][getDisplayedColumns().length];
        int rownum = 0;
        for (var player : players) {
            var hofPlayer = (HallOfFamePlayer) player;
            int column = 0;
            for ( var col : getDisplayedColumns()){
                if ( col instanceof  HallOfFameColumn hallOfFameColumn) {
                    m_clData[rownum][column] = hallOfFameColumn.getTableEntry(hofPlayer);
                }
                column++;
            }
            rownum++;
        }
        fireTableDataChanged();
    }
}
