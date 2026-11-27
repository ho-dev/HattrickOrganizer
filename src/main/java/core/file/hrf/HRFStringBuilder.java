package core.file.hrf;

import core.HO;
import core.constants.TeamConfidence;
import core.constants.TeamSpirit;
import core.constants.TrainingType;
import core.constants.player.*;
import core.file.xml.SafeInsertMap;
import core.model.enums.MatchType;
import core.model.match.MatchLineupTeam;
import core.model.match.MatchTacticType;
import core.model.match.MatchTeamAttitude;
import core.model.match.StyleOfPlay;
import core.model.player.IMatchRoleID;
import core.util.HODateTime;
import core.util.HOLogger;
import hattrickdata.Arena;
import hattrickdata.Capacity;
import hattrickdata.ExpandedCapacity;
import module.lineup.substitution.model.Substitution;
import module.youth.YouthPlayer;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.EMPTY;

public class HRFStringBuilder {

    private static final String HO_DATE_TIME_NOT_SET = EMPTY;
    private static final String GENDER_ID = "GenderID";

    private StringBuilder basicsStringBuilder;
    private StringBuilder clubStringBuilder;
    private StringBuilder economyStringBuilder;
    private StringBuilder lastLineupStringBuilder;
    private StringBuilder lineupStringBuilder;
    private StringBuilder playersStringBuilder;
    private StringBuilder prospectPlayersStringBuilder;
    private StringBuilder youthPlayersStringBuilder;
    private StringBuilder teamStringBuilder;
    private StringBuilder leagueStringBuilder;
    private StringBuilder arenaStringBuilder;
    private StringBuilder xtraStringBuilder;
    private StringBuilder staffStringBuilder;

    public StringBuilder createHRF() {
        StringBuilder ret = new StringBuilder();
        if (basicsStringBuilder != null) ret.append(basicsStringBuilder);
        if (leagueStringBuilder != null) ret.append(leagueStringBuilder);
        if (clubStringBuilder != null) ret.append(clubStringBuilder);
        if (teamStringBuilder != null) ret.append(teamStringBuilder);
        if (lineupStringBuilder != null) ret.append(lineupStringBuilder);
        if (economyStringBuilder != null) ret.append(economyStringBuilder);
        if (arenaStringBuilder != null) ret.append(arenaStringBuilder);
        if (playersStringBuilder != null) ret.append(playersStringBuilder);
        if (prospectPlayersStringBuilder != null) ret.append(prospectPlayersStringBuilder);
        if (youthPlayersStringBuilder != null) ret.append(youthPlayersStringBuilder);
        if (xtraStringBuilder != null) ret.append(xtraStringBuilder);
        if (lastLineupStringBuilder != null) ret.append(lastLineupStringBuilder);
        if (staffStringBuilder != null) ret.append(staffStringBuilder);
        return ret;
    }

    private void appendKeyValue(StringBuilder s, String key, String value){
        s.append(key).append("=").append(value!=null?value:"").append("\n");
    }
    private void appendKeyValue(StringBuilder s, String key, Integer value){
        s.append(key).append("=").append(value!=null?value:"").append("\n");
    }
    private void appendKeyValue(StringBuilder s, String key, Double value){
        s.append(key).append("=").append(value!=null?value:"").append("\n");
    }
    private void appendKeyValue(StringBuilder s, String key, boolean value){
        s.append(key).append("=").append(value?"1":"0").append("\n");
    }

    // TODO: fix the overload solution with 'Arena'
    public void createArena(Map<String, String> arenaDataMap) {
        arenaStringBuilder = new StringBuilder("[arena]\n");
        appendKeyValue(arenaStringBuilder, "arenaname", arenaDataMap.get("ArenaName"));
        appendKeyValue(arenaStringBuilder, "arenaid", arenaDataMap.get("ArenaID"));
        appendKeyValue(arenaStringBuilder, "antalStaplats", arenaDataMap.get("Terraces"));
        appendKeyValue(arenaStringBuilder, "antalSitt", arenaDataMap.get("Basic"));
        appendKeyValue(arenaStringBuilder, "antalTak", arenaDataMap.get("Roof"));
        appendKeyValue(arenaStringBuilder, "antalVIP", arenaDataMap.get("VIP"));
        appendKeyValue(arenaStringBuilder, "seatTotal", arenaDataMap.get("Total"));
        appendKeyValue(arenaStringBuilder, "expandingStaplats", arenaDataMap.get("ExTerraces"));
        appendKeyValue(arenaStringBuilder, "expandingSitt", arenaDataMap.get("ExBasic"));
        appendKeyValue(arenaStringBuilder, "expandingTak", arenaDataMap.get("ExRoof"));
        appendKeyValue(arenaStringBuilder, "expandingVIP", arenaDataMap.get("ExVIP"));
        appendKeyValue(arenaStringBuilder, "expandingSseatTotal", arenaDataMap.get("ExTotal"));
        appendKeyValue(arenaStringBuilder, "isExpanding", arenaDataMap.get("isExpanding"));
        appendKeyValue(arenaStringBuilder, "RebuiltDate", Optional.ofNullable(arenaDataMap.get("RebuiltDate")).orElse(HO_DATE_TIME_NOT_SET));
        appendKeyValue(arenaStringBuilder, "ExpansionDate", Optional.ofNullable(arenaDataMap.get("ExpansionDate")).orElse(HO_DATE_TIME_NOT_SET));
        appendKeyValue(arenaStringBuilder, "ArenaImage", arenaDataMap.get("ArenaImage"));
        appendKeyValue(arenaStringBuilder, "ArenaFallbackImage", arenaDataMap.get("ArenaFallbackImage"));
    }

    /**
     * Create the arena data.
     */
    public void createArena(Arena arena) {
        arenaStringBuilder = new StringBuilder("[arena]\n");
        appendKeyValue(arenaStringBuilder, "arenaname", arena.getName());
        appendKeyValue(arenaStringBuilder, "arenaid", arena.getId());
        appendKeyValue(arenaStringBuilder, "antalStaplats", arena.getCurrentCapacity().getTerraces());
        appendKeyValue(arenaStringBuilder, "antalSitt", arena.getCurrentCapacity().getBasic());
        appendKeyValue(arenaStringBuilder, "antalTak", arena.getCurrentCapacity().getRoof());
        appendKeyValue(arenaStringBuilder, "antalVIP", arena.getCurrentCapacity().getVip());
        appendKeyValue(arenaStringBuilder, "seatTotal", arena.getCurrentCapacity().getTotal());
        appendKeyValue(arenaStringBuilder, "expandingStaplats", arena.getExpandedCapacity().map(Capacity::getTerraces).orElse(0));
        appendKeyValue(arenaStringBuilder, "expandingSitt", arena.getExpandedCapacity().map(Capacity::getBasic).orElse(0));
        appendKeyValue(arenaStringBuilder, "expandingTak", arena.getExpandedCapacity().map(Capacity::getRoof).orElse(0));
        appendKeyValue(arenaStringBuilder, "expandingVIP", arena.getExpandedCapacity().map(Capacity::getVip).orElse(0));
        appendKeyValue(arenaStringBuilder, "expandingSseatTotal", arena.getExpandedCapacity().map(Capacity::getTotal).orElse(0));
        appendKeyValue(arenaStringBuilder, "isExpanding", arena.getExpandedCapacity().isPresent());
        appendKeyValue(arenaStringBuilder, "RebuiltDate", arena.getCurrentCapacity().getRebuiltDate().map(HODateTime::toHT).orElse(HO_DATE_TIME_NOT_SET));
        appendKeyValue(arenaStringBuilder, "ExpansionDate", arena.getExpandedCapacity().map(ExpandedCapacity::getExpansionDate).map(HODateTime::toHT).orElse(HO_DATE_TIME_NOT_SET));
        appendKeyValue(arenaStringBuilder, "ArenaImage", arena.getArenaImage());
        appendKeyValue(arenaStringBuilder, "ArenaFallbackImage", arena.getArenaFallbackImage());
    }

    /**
     * Create the basic data.
     */
    public void createBasics(Map<String, String> teamdetailsDataMap, Map<String, String> worldDataMap) {
        basicsStringBuilder = new StringBuilder("[basics]\n");
        appendKeyValue(basicsStringBuilder, "application", "HO");
        appendKeyValue(basicsStringBuilder, "appversion", HO.getHoBuild().getVersionShort());
        appendKeyValue(basicsStringBuilder, "date", teamdetailsDataMap.get("FetchedDate"));
        appendKeyValue(basicsStringBuilder, "season", worldDataMap.get("Season"));
        appendKeyValue(basicsStringBuilder, "seasonOffset", worldDataMap.get("SeasonOffset"));
        appendKeyValue(basicsStringBuilder, "matchround", worldDataMap.get("MatchRound"));
        appendKeyValue(basicsStringBuilder, "teamID", teamdetailsDataMap.get("TeamID"));
        appendKeyValue(basicsStringBuilder, "teamName", teamdetailsDataMap.get("TeamName"));
        appendKeyValue(basicsStringBuilder, "youthTeamID", teamdetailsDataMap.get("YouthTeamID"));
        appendKeyValue(basicsStringBuilder, "youthTeamName", teamdetailsDataMap.get("YouthTeamName"));
        appendKeyValue(basicsStringBuilder, "activationDate", teamdetailsDataMap.get("ActivationDate"));
        appendKeyValue(basicsStringBuilder, "owner", teamdetailsDataMap.get("Loginname"));
        appendKeyValue(basicsStringBuilder, "ownerHomepage", teamdetailsDataMap.get("HomePage"));
        appendKeyValue(basicsStringBuilder, "countryID", worldDataMap.get("CountryID"));
        appendKeyValue(basicsStringBuilder, "leagueID", teamdetailsDataMap.get("LeagueID"));
        appendKeyValue(basicsStringBuilder, "regionID", teamdetailsDataMap.get("RegionID"));
        appendKeyValue(basicsStringBuilder, "hasSupporter", teamdetailsDataMap.get("HasSupporter"));
        appendKeyValue(basicsStringBuilder, "genderID", teamdetailsDataMap.get(GENDER_ID));
        appendKeyValue(basicsStringBuilder, "leagueSystemID", teamdetailsDataMap.get("LeagueSystemID"));
        appendKeyValue(basicsStringBuilder, "LastLeagueStatisticsMatchRound", 0);        //TODO: fix this
        appendKeyValue(basicsStringBuilder, "LastLeagueStatisticsSeason", 0);        //TODO: fix this
    }

    /**
     * Create the club data.
     */
    public void createClub(Map<String, String> clubDataMap, Map<String, String> economyDataMap, Map<String, String> teamdetailsDataMap) {
        clubStringBuilder = new StringBuilder("[club]\n");
        appendKeyValue(clubStringBuilder, "hjTranare", clubDataMap.get("AssistantTrainers"));
        appendKeyValue(clubStringBuilder, "psykolog", clubDataMap.get("Psychologists"));
        appendKeyValue(clubStringBuilder, "presstalesman", clubDataMap.get("PressSpokesmen"));
        appendKeyValue(clubStringBuilder, "lakare", clubDataMap.get("Doctors"));
        appendKeyValue(clubStringBuilder, "financialDirectorLevels", clubDataMap.get("FinancialDirectorLevels"));
        appendKeyValue(clubStringBuilder, "formCoachLevels", clubDataMap.get("FormCoachLevels"));
        appendKeyValue(clubStringBuilder, "tacticalAssistantLevels", clubDataMap.get("TacticalAssistantLevels"));
        appendKeyValue(clubStringBuilder, "juniorverksamhet", clubDataMap.get("YouthLevel"));
        appendKeyValue(clubStringBuilder, "undefeated", teamdetailsDataMap.get("NumberOfUndefeated"));
        appendKeyValue(clubStringBuilder, "victories", teamdetailsDataMap.get("NumberOfVictories"));
        appendKeyValue(clubStringBuilder, "fanclub", economyDataMap.get("FanClubSize"));
        appendKeyValue(clubStringBuilder, "GlobalRanking", teamdetailsDataMap.get("GlobalRanking"));
        appendKeyValue(clubStringBuilder, "LeagueRanking", teamdetailsDataMap.get("LeagueRanking"));
        appendKeyValue(clubStringBuilder, "RegionRanking", teamdetailsDataMap.get("RegionRanking"));
        appendKeyValue(clubStringBuilder, "PowerRating", teamdetailsDataMap.get("PowerRating"));
    }

    /**
     * Add the economy data to the HRF buffer
     */
    public void createEconomy(Map<String, String> economyDataMap) {
        economyStringBuilder = new StringBuilder("[economy]\n");
        appendKeyValue(economyStringBuilder, "Cash", economyDataMap.get("Cash"));
        appendKeyValue(economyStringBuilder, "ExpectedCash", economyDataMap.get("ExpectedCash"));

        if (economyDataMap.get("SponsorsPopularity") != null) {
            appendKeyValue(economyStringBuilder, "SupportersPopularity", economyDataMap.get("SupportersPopularity"));
            appendKeyValue(economyStringBuilder, "SponsorsPopularity", economyDataMap.get("SponsorsPopularity"));
            appendKeyValue(economyStringBuilder, "PlayingMatch", "false");
        } else {
            appendKeyValue(economyStringBuilder, "PlayingMatch", "true");
        }

        // recreate defect IncomeTemporary field for compatibility reasons
        int iIncomeTemporary = Integer.parseInt(economyDataMap.get("IncomeSoldPlayers")) +
                Integer.parseInt(economyDataMap.get("IncomeSoldPlayersCommission")) +
                Integer.parseInt(economyDataMap.get("IncomeTemporary"));
        int iCostsTemporary = Integer.parseInt(economyDataMap.get("CostsBoughtPlayers")) + Integer.parseInt(economyDataMap.get("CostsArenaBuilding"));
        int iLastIncomeTemporary = Integer.parseInt(economyDataMap.get("LastIncomeSoldPlayers")) +
                Integer.parseInt(economyDataMap.get("LastIncomeSoldPlayersCommission")) +
                Integer.parseInt(economyDataMap.get("LastIncomeTemporary"));
        int iLastCostsTemporary = Integer.parseInt(economyDataMap.get("LastCostsBoughtPlayers")) + Integer.parseInt(economyDataMap.get("LastCostsArenaBuilding"));

        appendKeyValue(economyStringBuilder, "IncomeSpectators", economyDataMap.get("IncomeSpectators"));
        appendKeyValue(economyStringBuilder, "IncomeSponsors", economyDataMap.get("IncomeSponsors"));
        appendKeyValue(economyStringBuilder, "IncomeSponsorsBonus", economyDataMap.get("IncomeSponsorsBonus"));
        appendKeyValue(economyStringBuilder, "IncomeFinancial", economyDataMap.get("IncomeFinancial"));
        appendKeyValue(economyStringBuilder, "IncomeSoldPlayers", economyDataMap.get("IncomeSoldPlayers"));
        appendKeyValue(economyStringBuilder, "IncomeSoldPlayersCommission", economyDataMap.get("IncomeSoldPlayersCommission"));
        appendKeyValue(economyStringBuilder, "IncomeTemporary", iIncomeTemporary);  // recreate defect IncomeTemporary field for compatibility reasons
        appendKeyValue(economyStringBuilder, "IncomeSum", economyDataMap.get("IncomeSum"));
        appendKeyValue(economyStringBuilder, "CostsArena", economyDataMap.get("CostsArena"));
        appendKeyValue(economyStringBuilder, "CostsPlayers", economyDataMap.get("CostsPlayers"));
        appendKeyValue(economyStringBuilder, "CostsFinancial", economyDataMap.get("CostsFinancial"));
        appendKeyValue(economyStringBuilder, "CostsStaff", economyDataMap.get("CostsStaff"));
        appendKeyValue(economyStringBuilder, "CostsBoughtPlayers", economyDataMap.get("CostsBoughtPlayers"));
        appendKeyValue(economyStringBuilder, "CostsArenaBuilding", economyDataMap.get("CostsArenaBuilding"));
        appendKeyValue(economyStringBuilder, "CostsTemporary", iCostsTemporary); // recreate defect CostsTemporary field for compatibility reasons
        appendKeyValue(economyStringBuilder, "CostsYouth", economyDataMap.get("CostsYouth"));
        appendKeyValue(economyStringBuilder, "CostsSum", economyDataMap.get("CostsSum"));
        appendKeyValue(economyStringBuilder, "ExpectedWeeksTotal", economyDataMap.get("ExpectedWeeksTotal"));
        appendKeyValue(economyStringBuilder, "LastIncomeSpectators", economyDataMap.get("LastIncomeSpectators"));
        appendKeyValue(economyStringBuilder, "LastIncomeSponsors", economyDataMap.get("LastIncomeSponsors"));
        appendKeyValue(economyStringBuilder, "LastIncomeSponsorsBonus", economyDataMap.get("LastIncomeSponsorsBonus"));
        appendKeyValue(economyStringBuilder, "LastIncomeFinancial", economyDataMap.get("LastIncomeFinancial"));
        appendKeyValue(economyStringBuilder, "LastIncomeSoldPlayers", economyDataMap.get("LastIncomeSoldPlayers"));
        appendKeyValue(economyStringBuilder, "LastIncomeSoldPlayersCommission", economyDataMap.get("LastIncomeSoldPlayersCommission"));
        appendKeyValue(economyStringBuilder, "LastIncomeTemporary", iLastIncomeTemporary);  // recreate defect LastIncomeTemporary field for compatibility reasons
        appendKeyValue(economyStringBuilder, "LastIncomeSum", economyDataMap.get("LastIncomeSum"));
        appendKeyValue(economyStringBuilder, "lastCostsArena", economyDataMap.get("LastCostsArena"));
        appendKeyValue(economyStringBuilder, "LastCostsPlayers", economyDataMap.get("LastCostsPlayers"));
        appendKeyValue(economyStringBuilder, "LastCostsFinancial", economyDataMap.get("LastCostsFinancial"));
        appendKeyValue(economyStringBuilder, "lastCostsPersonal", economyDataMap.get("LastCostsStaff"));
        appendKeyValue(economyStringBuilder, "LastCostsBoughtPlayers", economyDataMap.get("LastCostsBoughtPlayers"));
        appendKeyValue(economyStringBuilder, "LastCostsArenaBuilding", economyDataMap.get("LastCostsArenaBuilding"));
        appendKeyValue(economyStringBuilder, "LastCostsTemporary", iLastCostsTemporary); // recreate defect LastCostsTemporary field for compatibility reasons
        appendKeyValue(economyStringBuilder, "LastCostsYouth", economyDataMap.get("LastCostsYouth"));
        appendKeyValue(economyStringBuilder, "LastCostsSum", economyDataMap.get("LastCostsSum"));
        appendKeyValue(economyStringBuilder, "LastWeeksTotal", economyDataMap.get("LastWeeksTotal"));
    }

    private static String getPlayerIdByPositionValue(MatchLineupTeam team, int position){
        var matchLineupPosition = team.getPlayerByPosition(position);
        if ( matchLineupPosition != null){
            return String.valueOf(matchLineupPosition.getPlayerId());
        }
        return "0";
    }

    private static String getBehaviourByPositionValue(MatchLineupTeam team, int position){
        var matchLineupPosition = team.getPlayerByPosition(position);
        if ( matchLineupPosition != null){
            return String.valueOf(matchLineupPosition.getBehaviour());
        }
        return "0";
    }

    /**
     * Create last lineup section.
     */
    public void createLastLineUp(MatchLineupTeam matchLineupTeam, Map<String, String> teamdetailsDataMap) {
        lastLineupStringBuilder = new StringBuilder("[lastlineup]\n");

        appendKeyValue(lastLineupStringBuilder, "trainer", teamdetailsDataMap.get("TrainerID"));

        try {
            if (matchLineupTeam != null ) {
                appendKeyValue(lastLineupStringBuilder, "installning", MatchTeamAttitude.toInt(matchLineupTeam.getMatchTeamAttitude()));
                appendKeyValue(lastLineupStringBuilder, "tactictype", MatchTacticType.toInt(matchLineupTeam.getMatchTacticType()));
                // The field is coach modifier in matchOrders and StyleOfPlay in MatchLineup
                // but we both named it styleOfPlay
                appendKeyValue(lastLineupStringBuilder, "styleOfPlay", StyleOfPlay.toInt(matchLineupTeam.getStyleOfPlay()));
                appendKeyValue(lastLineupStringBuilder, "keeper", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.keeper));
                appendKeyValue(lastLineupStringBuilder, "rightBack", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.rightBack));
                appendKeyValue(lastLineupStringBuilder, "insideBack1", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.rightCentralDefender));
                appendKeyValue(lastLineupStringBuilder, "insideBack2", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.leftCentralDefender));
                appendKeyValue(lastLineupStringBuilder, "insideBack3", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.middleCentralDefender));
                appendKeyValue(lastLineupStringBuilder, "leftBack", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.leftBack));
                appendKeyValue(lastLineupStringBuilder, "rightWinger",getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.rightWinger));
                appendKeyValue(lastLineupStringBuilder, "insideMid1", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.rightInnerMidfield));
                appendKeyValue(lastLineupStringBuilder, "insideMid2", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.leftInnerMidfield));
                appendKeyValue(lastLineupStringBuilder, "insideMid3", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.centralInnerMidfield));
                appendKeyValue(lastLineupStringBuilder, "leftWinger", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.leftWinger));
                appendKeyValue(lastLineupStringBuilder, "forward1", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.rightForward));
                appendKeyValue(lastLineupStringBuilder, "forward2", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.leftForward));
                appendKeyValue(lastLineupStringBuilder, "forward3", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.centralForward));
                appendKeyValue(lastLineupStringBuilder, "substBack", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.substCD1));
                appendKeyValue(lastLineupStringBuilder, "substInsideMid", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.substIM1));
                appendKeyValue(lastLineupStringBuilder, "substWinger", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.substWI1));
                appendKeyValue(lastLineupStringBuilder, "substKeeper", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.substGK1));
                appendKeyValue(lastLineupStringBuilder, "substForward", getPlayerIdByPositionValue(matchLineupTeam, IMatchRoleID.substFW1));
                appendKeyValue(lastLineupStringBuilder, "captain", matchLineupTeam.getLineup().getCaptain());
                appendKeyValue(lastLineupStringBuilder, "kicker1", matchLineupTeam.getLineup().getKicker());

                appendKeyValue(lastLineupStringBuilder, "behrightBack", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.rightBack));
                appendKeyValue(lastLineupStringBuilder, "behinsideBack1", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.rightCentralDefender));
                appendKeyValue(lastLineupStringBuilder, "behinsideBack2", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.leftCentralDefender));
                appendKeyValue(lastLineupStringBuilder, "behinsideBack3", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.middleCentralDefender));
                appendKeyValue(lastLineupStringBuilder, "behleftBack", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.leftBack));
                appendKeyValue(lastLineupStringBuilder, "behrightWinger", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.rightWinger));
                appendKeyValue(lastLineupStringBuilder, "behinsideMid1", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.rightInnerMidfield));
                appendKeyValue(lastLineupStringBuilder, "behinsideMid2", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.leftInnerMidfield));
                appendKeyValue(lastLineupStringBuilder, "behinsideMid3", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.centralInnerMidfield));
                appendKeyValue(lastLineupStringBuilder, "behleftWinger", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.leftWinger));
                appendKeyValue(lastLineupStringBuilder, "behforward1", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.rightForward));
                appendKeyValue(lastLineupStringBuilder, "behforward2", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.leftForward));
                appendKeyValue(lastLineupStringBuilder, "behforward3", getBehaviourByPositionValue(matchLineupTeam, IMatchRoleID.centralForward));

                int i = 0;
                for (Substitution sub : matchLineupTeam.getSubstitutions()) {
                    if (sub != null) {
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"playerOrderID", sub.getPlayerOrderId());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"playerIn", sub.getObjectPlayerID());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"playerOut", sub.getSubjectPlayerID());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"orderType", (int) sub.getOrderType().getId());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"matchMinuteCriteria", sub.getMatchMinuteCriteria());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"pos", (int) sub.getRoleId());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"behaviour", (int) sub.getBehaviour());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"card", (int) sub.getRedCardCriteria().getId());
                        appendKeyValue(lastLineupStringBuilder, "subst"+i+"standing", (int) sub.getStanding().getId());
                        i++;
                    }
                }
            }
        } catch (Exception e) {
            HOLogger.instance().debug(HRFStringBuilder.class,
                    "Error(last lineup): " + e);
        }
    }

    /**
     * Create the league data.
     */
    public void createLeague(Map<String, String> ligaDataMap) {
        leagueStringBuilder = new StringBuilder("[league]\n");
        appendKeyValue(leagueStringBuilder,"serie",ligaDataMap.get("LeagueLevelUnitName"));
        appendKeyValue(leagueStringBuilder,"spelade",ligaDataMap.get("Matches"));
        appendKeyValue(leagueStringBuilder,"gjorda",ligaDataMap.get("GoalsFor"));
        appendKeyValue(leagueStringBuilder,"inslappta",ligaDataMap.get("GoalsAgainst"));
        appendKeyValue(leagueStringBuilder,"poang",ligaDataMap.get("Points"));
        appendKeyValue(leagueStringBuilder,"placering",ligaDataMap.get("Position"));
    }

    /**
     * Creates the lineup data.
     *  @param trainerId
     *            The playerId of the trainer of the club.
     * @param teamId
     * 			team id (-1 for lineup templates)
     * @param nextLineup
     * 			map containing the lineup
     */
    public void createLineUp(String trainerId, int teamId, Map<String, String> nextLineup) {
        lineupStringBuilder = new StringBuilder("[lineup]\n");
        if (nextLineup != null) {
            var matchId = NumberUtils.toInt(nextLineup.get("MatchID"),0);
            var matchtype = NumberUtils.toInt(nextLineup.get("MatchType"), MatchType.NONE.getMatchTypeId());

            try {
                appendKeyValue(lineupStringBuilder,"teamid",teamId);
                appendKeyValue(lineupStringBuilder,"matchid",matchId);
                appendKeyValue(lineupStringBuilder,"matchtyp",matchtype);
                appendKeyValue(lineupStringBuilder,"trainer",trainerId);
                appendKeyValue(lineupStringBuilder,"installning",nextLineup.get("Attitude"));
                appendKeyValue(lineupStringBuilder,"styleOfPlay",nextLineup.get("StyleOfPlay"));
                appendKeyValue(lineupStringBuilder,"tactictype",nextLineup.get("TacticType"));
                appendKeyValue(lineupStringBuilder,"keeper",getPlayerForNextLineup("KeeperID", nextLineup))	;
                appendKeyValue(lineupStringBuilder,"rightBack",getPlayerForNextLineup("RightBackID", nextLineup));
                appendKeyValue(lineupStringBuilder,"rightCentralDefender",getPlayerForNextLineup("RightCentralDefenderID",nextLineup));
                appendKeyValue(lineupStringBuilder,"leftCentralDefender",getPlayerForNextLineup("LeftCentralDefenderID",nextLineup));
                appendKeyValue(lineupStringBuilder,"middleCentralDefender",getPlayerForNextLineup("MiddleCentralDefenderID",nextLineup));
                appendKeyValue(lineupStringBuilder,"leftBack",getPlayerForNextLineup("LeftBackID", nextLineup))	;
                appendKeyValue(lineupStringBuilder,"rightwinger",getPlayerForNextLineup("RightWingerID", nextLineup));
                appendKeyValue(lineupStringBuilder,"rightInnerMidfield",getPlayerForNextLineup("RightInnerMidfieldID",nextLineup));
                appendKeyValue(lineupStringBuilder,"leftInnerMidfield",getPlayerForNextLineup("LeftInnerMidfieldID",nextLineup));
                appendKeyValue(lineupStringBuilder,"middleInnerMidfield",getPlayerForNextLineup("CentralInnerMidfieldID",nextLineup));
                appendKeyValue(lineupStringBuilder,"leftwinger",getPlayerForNextLineup("LeftWingerID", nextLineup));
                appendKeyValue(lineupStringBuilder,"rightForward",getPlayerForNextLineup("RightForwardID", nextLineup));
                appendKeyValue(lineupStringBuilder,"leftForward",getPlayerForNextLineup("LeftForwardID", nextLineup));
                appendKeyValue(lineupStringBuilder,"centralForward",getPlayerForNextLineup("CentralForwardID",nextLineup));
                appendKeyValue(lineupStringBuilder,"substgk1",getPlayerForNextLineup("substGK1ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substgk2",getPlayerForNextLineup("substGK2ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substcd1",getPlayerForNextLineup("substCD1ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substcd2",getPlayerForNextLineup("substCD2ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substwb1",getPlayerForNextLineup("substWB1ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substwb2",getPlayerForNextLineup("substWB2ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substim1",getPlayerForNextLineup("substIM1ID",nextLineup));
                appendKeyValue(lineupStringBuilder,"substim2",getPlayerForNextLineup("substIM2ID",nextLineup));
                appendKeyValue(lineupStringBuilder,"substwi1",getPlayerForNextLineup("substWI1ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substwi2",getPlayerForNextLineup("substWI2ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substfw1",getPlayerForNextLineup("substFW1ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substfw2",getPlayerForNextLineup("substFW2ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substxt1",getPlayerForNextLineup("substXT1ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"substxt2",getPlayerForNextLineup("substXT2ID", nextLineup));
                appendKeyValue(lineupStringBuilder,"captain",getPlayerForNextLineup("CaptainID", nextLineup));
                appendKeyValue(lineupStringBuilder,"kicker1",getPlayerForNextLineup("KickerID", nextLineup));

                appendKeyValue(lineupStringBuilder,"order_rightback",getPlayerOrderForNextLineup("RightBackOrder",	nextLineup));
                appendKeyValue(lineupStringBuilder,"order_rightCentralDefender",getPlayerOrderForNextLineup("RightCentralDefenderOrder", nextLineup));
                appendKeyValue(lineupStringBuilder,"order_leftCentralDefender",getPlayerOrderForNextLineup("LeftCentralDefenderOrder", nextLineup));
                appendKeyValue(lineupStringBuilder,"order_middleCentralDefender",getPlayerOrderForNextLineup("MiddleCentralDefenderOrder", nextLineup));
                appendKeyValue(lineupStringBuilder,"order_leftBack",getPlayerOrderForNextLineup("LeftBackOrder",nextLineup));
                appendKeyValue(lineupStringBuilder,"order_rightWinger",getPlayerOrderForNextLineup("RightWingerOrder",	nextLineup));
                appendKeyValue(lineupStringBuilder,"order_rightInnerMidfield",getPlayerOrderForNextLineup("RightInnerMidfieldOrder", nextLineup));
                appendKeyValue(lineupStringBuilder,"order_leftInnerMidfield",getPlayerOrderForNextLineup("LeftInnerMidfieldOrder", nextLineup));
                appendKeyValue(lineupStringBuilder,"order_centralInnerMidfield",getPlayerOrderForNextLineup("CentralInnerMidfieldOrder", nextLineup));
                appendKeyValue(lineupStringBuilder,"order_leftWinger",getPlayerOrderForNextLineup("LeftWingerOrder",nextLineup));
                appendKeyValue(lineupStringBuilder,"order_rightForward",getPlayerOrderForNextLineup("RightForwardOrder",nextLineup));
                appendKeyValue(lineupStringBuilder,"order_leftForward",getPlayerOrderForNextLineup("LeftForwardOrder",nextLineup));
                appendKeyValue(lineupStringBuilder,"order_centralForward",getPlayerOrderForNextLineup("CentralForwardOrder",	nextLineup));

                int iSub=-1;
                String playerOrderIdString;
                while ((playerOrderIdString = getMatchOrderInfo( nextLineup, ++iSub, "playerOrderID")) != null ) {
                    lineupStringBuilder.append(playerOrderIdString)
                            .append(getMatchOrderInfo(nextLineup, iSub, "playerIn"))
                            .append(getMatchOrderInfo(nextLineup, iSub, "playerOut"))
                            .append(getMatchOrderInfo(nextLineup, iSub, "orderType"))
                            .append(getMatchOrderInfo(nextLineup, iSub, "matchMinuteCriteria"))
                            .append(getMatchOrderInfo(nextLineup, iSub, "pos"))
                            .append(getMatchOrderInfo(nextLineup, iSub, "behaviour"))
                            .append(getMatchOrderInfo(nextLineup, iSub, "card"))
                            .append(getMatchOrderInfo(nextLineup, iSub, "standing"));
                }

                for (int i = 0; i < 11; i++) {
                    String key = "PenaltyTaker" + i;
                    appendKeyValue(lineupStringBuilder,"penalty"+i, getPlayerForNextLineup(key, nextLineup));
                }

            } catch (Exception e) {
                HOLogger.instance().debug(HRFStringBuilder.class,
                        "Error(lineup): " + e);
            }
        }
    }

    private static String getMatchOrderInfo(Map<String, String> nextLineup, int i, String key) {
        String _key = "subst"+i+key;
        var value = nextLineup.get(_key);
        if ( value != null)	return _key + "=" + value + '\n';
        return null;
    }

    /**
     * Create the player data.
     */
    public void createPlayers(MatchLineupTeam matchLineupTeam, List<SafeInsertMap> playersData) {
        playersStringBuilder = new StringBuilder();
        for (var ht : playersData) {
            addPlayerToStringBuilder(playersStringBuilder, "player", ht);
            var rating = 0;
            if (matchLineupTeam != null){
                var playerId = ToInteger(ht.get("PlayerID"));
                if ( playerId != null){
                    var player = matchLineupTeam.getPlayerByID(playerId);
                    if ( player != null){
                        rating = (int)(player.getRating() * 2);
                    }
                }
            }
            appendKeyValue(playersStringBuilder, "rating", String.valueOf(rating));
        }
    }

    private void addPlayerToStringBuilder(StringBuilder stringBuilder, String prefix, SafeInsertMap ht) {
        stringBuilder.append("[").append(prefix).append(ht.get("PlayerID")).append("]\n");

        var firstName = ht.get("FirstName");
        var lastName = ht.get("LastName");
        var nickName = ht.get("NickName");
        if (nickName != null && !nickName.isEmpty()) {
            appendKeyValue(stringBuilder, "name", firstName + " '" + nickName + "' " + lastName);
        } else {
            appendKeyValue(stringBuilder, "name", firstName + " " + lastName);
        }
        appendKeyValue(stringBuilder, "firstname", ht.get("FirstName"));
        appendKeyValue(stringBuilder, "nickname", ht.get("NickName"));
        appendKeyValue(stringBuilder, "lastname", ht.get("LastName"));
        // NT team shows team name of the player
        appendKeyValue(stringBuilder, "TeamID", ht.get("TeamID"));
        appendKeyValue(stringBuilder, "TeamName", ht.get("TeamName"));
        appendKeyValue(stringBuilder, "ald", ht.get("Age"));
        appendKeyValue(stringBuilder, "agedays", ht.get("AgeDays"));
        appendKeyValue(stringBuilder, "arrivaldate", ht.get("ArrivalDate"));
        appendKeyValue(stringBuilder, "ska", ht.get("InjuryLevel"));
        appendKeyValue(stringBuilder, "for", ht.get("PlayerForm"));
        appendKeyValue(stringBuilder, "uth", ht.get("StaminaSkill"));
        appendKeyValue(stringBuilder, "spe", ht.get("PlaymakerSkill"));
        appendKeyValue(stringBuilder, "mal", ht.get("ScorerSkill"));
        appendKeyValue(stringBuilder, "fra", ht.get("PassingSkill"));
        appendKeyValue(stringBuilder, "ytt", ht.get("WingerSkill"));
        appendKeyValue(stringBuilder, "fas", ht.get("SetPiecesSkill"));
        appendKeyValue(stringBuilder, "bac", ht.get("DefenderSkill"));
        appendKeyValue(stringBuilder, "mlv", ht.get("KeeperSkill"));
        appendKeyValue(stringBuilder, "rut", ht.get("Experience"));
        appendKeyValue(stringBuilder, "loy", ht.get("Loyalty"));
        appendKeyValue(stringBuilder, "homegr", ht.get("MotherClubBonus"));
        appendKeyValue(stringBuilder, "led", ht.get("Leadership"));
        appendKeyValue(stringBuilder, "sal", ht.get("Salary"));
        appendKeyValue(stringBuilder, "mkt", ht.get("MarketValue"));
        appendKeyValue(stringBuilder, "gev", ht.get("CareerGoals"));
        appendKeyValue(stringBuilder, "gtl", ht.get("LeagueGoals"));
        appendKeyValue(stringBuilder, "gtc", ht.get("CupGoals"));
        appendKeyValue(stringBuilder, "gtt", ht.get("FriendliesGoals"));
        appendKeyValue(stringBuilder, "GoalsCurrentTeam", ht.get("GoalsCurrentTeam"));
        appendKeyValue(stringBuilder, "CareerAssists", ht.get("CareerAssists"));
        appendKeyValue(stringBuilder, "AssistsCurrentTeam", ht.get("AssistsCurrentTeam"));
        appendKeyValue(stringBuilder, GENDER_ID, ht.get(GENDER_ID));
        appendKeyValue(stringBuilder, "MatchesCurrentTeam", ht.get("MatchesCurrentTeam"));
        appendKeyValue(stringBuilder, "hat", ht.get("CareerHattricks"));
        appendKeyValue(stringBuilder, "CountryID", ht.get("CountryID"));
        appendKeyValue(stringBuilder, "warnings", ht.get("Cards"));
        appendKeyValue(stringBuilder, "speciality", ht.get("Specialty"));
        appendKeyValue(stringBuilder, "specialityLabel", PlayerSpeciality.toString(ToInteger(ht.get("Specialty"))));
        appendKeyValue(stringBuilder, "gentleness", ht.get("Agreeability"));
        appendKeyValue(stringBuilder, "gentlenessLabel", PlayerAgreeability.toString(ToInteger(ht.get("Agreeability"))));
        appendKeyValue(stringBuilder, "honesty", ht.get("Honesty"));
        appendKeyValue(stringBuilder, "honestyLabel", PlayerHonesty.toString(ToInteger(ht.get("Honesty"))));
        appendKeyValue(stringBuilder, "Aggressiveness", ht.get("Aggressiveness"));
        appendKeyValue(stringBuilder, "AggressivenessLabel", PlayerAggressiveness.toString(ToInteger(ht.get("Aggressiveness"))));

        appendKeyValue(stringBuilder, "TrainerType", ht.get("TrainerType"));
        appendKeyValue(stringBuilder, "ContractDate", ht.get("ContractDate"));
        appendKeyValue(stringBuilder, "Cost", ht.get("Cost"));
        appendKeyValue(stringBuilder, "TrainerSkillLevel", ht.get("TrainerSkillLevel"));
        appendKeyValue(stringBuilder, "TrainerStatus", ht.get("TrainerStatus"));

        appendKeyValue(stringBuilder, "LastMatch_Date", ht.get("LastMatch_Date"));
        appendKeyValue(stringBuilder, "LastMatch_Rating", ht.get("LastMatch_Rating"));
        appendKeyValue(stringBuilder, "LastMatch_id", ht.get("LastMatch_id"));
        appendKeyValue(stringBuilder, "LastMatch_PositionCode", ht.get("LastMatch_PositionCode"));
        appendKeyValue(stringBuilder, "LastMatch_PlayedMinutes", ht.get("LastMatch_PlayedMinutes"));
        appendKeyValue(stringBuilder, "LastMatch_RatingEndOfGame", ht.get("LastMatch_RatingEndOfGame"));

        String lastMatchType = ht.getOrDefault("LastMatch_Type", "0");
        appendKeyValue(stringBuilder, "LastMatch_Type", lastMatchType);

//        var rating = 0;
//        if (matchLineupTeam != null){
//            var playerId = ToInteger(ht.get("PlayerID"));
//            if ( playerId != null){
//                var player = matchLineupTeam.getPlayerByID(playerId);
//                if ( player != null){
//                    rating = (int)(player.getRating() * 2);
//                }
//            }
//        }
//        appendKeyValue(playersStringBuilder, "rating", String.valueOf(rating));
        appendKeyValueIfNotNull(ht, stringBuilder, "PlayerNumber", "");

        appendKeyValue(stringBuilder, "TransferListed", ht.get("TransferListed"));
        appendKeyValue(stringBuilder, "NationalTeamID", ht.get("NationalTeamID"));
        appendKeyValue(stringBuilder, "Caps", ht.get("Caps"));
        appendKeyValue(stringBuilder, "CapsU20", ht.get("CapsU20"));
        appendKeyValue(stringBuilder, "PlayerCategoryId", ht.get("PlayerCategoryId"));
        // We transport all data through the hrf file.
        // We have to replace the new lines
        appendKeyValue(stringBuilder, "Statement", serializeMultiLine(ht.get("Statement")));
        appendKeyValue(stringBuilder, "OwnerNotes", serializeMultiLine(ht.get("OwnerNotes")));

        appendKeyValueIfNotNull(ht, stringBuilder, "LineupDisabled", "false");
    }

    public void createProspectPlayers(List<SafeInsertMap> prospectPlayer) {
        prospectPlayersStringBuilder = new StringBuilder();
        for (var ht : prospectPlayer) {
            addPlayerToStringBuilder(prospectPlayersStringBuilder, "prospectplayer", ht);
        }
    }

    private Integer ToInteger(String string) {
        if (string != null){
            return Integer.parseInt(string);
        }
        return null;
    }

    private void appendKeyValueIfNotNull(SafeInsertMap ht, StringBuilder s, String key, String defaultValue) {
        var property = ht.get(key);
        if (property == null || property.isEmpty()) {
            property = defaultValue;
        }
        appendKeyValue(s, key, property);
    }

    public static String serializeMultiLine(String value){
        if ( value != null ){
            return value.replaceAll("\\R", "<br>");
        }
        return "";
    }

    public static String deserializeMultiLine(String value) {
        if (value != null) {
            return value.replace("<br>", "\n");
        }
        return "";
    }

    /**
     * Append youth player data to buffer
     */
    public void appendYouthPlayers(List<SafeInsertMap> playersData) {
        youthPlayersStringBuilder = new StringBuilder();

        for (var player : playersData) {
            youthPlayersStringBuilder.append("[youthplayer").append(player.get("YouthPlayerID")).append(']').append('\n');
            appendHRFLine(youthPlayersStringBuilder, player, "FirstName");
            appendHRFLine(youthPlayersStringBuilder, player, "NickName");
            appendHRFLine(youthPlayersStringBuilder, player, "LastName");
            appendHRFLine(youthPlayersStringBuilder, player, "Age");
            appendHRFLine(youthPlayersStringBuilder, player, "AgeDays");
            appendHRFLine(youthPlayersStringBuilder, player, "ArrivalDate");
            appendHRFLine(youthPlayersStringBuilder, player, "CanBePromotedIn");
            appendHRFLine(youthPlayersStringBuilder, player, "PlayerNumber");

            appendKeyValue(youthPlayersStringBuilder, "Statement", serializeMultiLine(player.get("Statement")));
            appendKeyValue(youthPlayersStringBuilder, "OwnerNotes", serializeMultiLine(player.get("OwnerNotes")));

            appendHRFLine(youthPlayersStringBuilder, player, "PlayerCategoryID");
            appendHRFLine(youthPlayersStringBuilder, player, "Cards");
            appendHRFLine(youthPlayersStringBuilder, player, "InjuryLevel");
            appendHRFLine(youthPlayersStringBuilder, player, "Specialty");
            appendHRFLine(youthPlayersStringBuilder, player, "CareerGoals");
            appendHRFLine(youthPlayersStringBuilder, player, "CareerHattricks");
            appendHRFLine(youthPlayersStringBuilder, player, "LeagueGoals");
            appendHRFLine(youthPlayersStringBuilder, player, "FriendlyGoals");
            appendHRFLine(youthPlayersStringBuilder, player, GENDER_ID);

            for (var skillId : YouthPlayer.skillIds) {
                appendHRFSkillLines(youthPlayersStringBuilder, player, skillId);
            }

            appendHRFLine(youthPlayersStringBuilder, player, "ScoutId");
            appendHRFLine(youthPlayersStringBuilder, player, "ScoutName");
            appendHRFLine(youthPlayersStringBuilder, player, "ScoutingRegionID");

            int i = 0;
            while (true) {
                if (!appendScoutComment(youthPlayersStringBuilder, player, i++)) break;
            }

            appendHRFLine(youthPlayersStringBuilder, player, "YouthMatchID");
            appendHRFLine(youthPlayersStringBuilder, player, "YouthMatchDate");
            appendHRFLine(youthPlayersStringBuilder, player, "PositionCode");
            appendHRFLine(youthPlayersStringBuilder, player, "PlayedMinutes");
            appendHRFLine(youthPlayersStringBuilder, player, "Rating");
        }
    }

    private boolean appendScoutComment(StringBuilder buffer, SafeInsertMap player, int i) {
        var prefix = "ScoutComment"+i;

        var text = player.get(prefix+"Text");
        if ( text != null){
            appendHRFLine(buffer, player, prefix+"Text");
            appendHRFLine(buffer, player, prefix+"Type");
            appendHRFLine(buffer, player, prefix+"Variation");
            appendHRFLine(buffer, player, prefix+"SkillType");
            appendHRFLine(buffer, player, prefix+"SkillLevel");
            return true;
        }
        return false;
    }

    private void appendHRFSkillLines(StringBuilder buffer, SafeInsertMap player, PlayerSkill skillId) {
        var skill = skillId.getXMLElementName() + "Skill";
        appendHRFLine(buffer, player, skill);
        appendHRFLine(buffer, player, skill+"IsAvailable");
        appendHRFLine(buffer, player, skill+"IsMaxReached");
        appendHRFLine(buffer, player, skill+"MayUnlock");
        skill += "Max";
        appendHRFLine(buffer, player, skill);
        appendHRFLine(buffer, player, skill+"IsAvailable");
        appendHRFLine(buffer, player, skill+"MayUnlock");
    }

    private void appendHRFLine(StringBuilder buffer, SafeInsertMap player, String key) {
        appendKeyValue( buffer, key, player.get(key));
    }

    /**
     * Create team related data (training, confidence, formation experience,
     * etc.).
     */
    public void createTeam(Map<String, String> trainingDataMap) {
        teamStringBuilder = new StringBuilder("[team]\n");
        appendKeyValue(teamStringBuilder,"trLevel",trainingDataMap.get("TrainingLevel"));
        appendKeyValue(teamStringBuilder,"staminaTrainingPart", trainingDataMap.get("StaminaTrainingPart"));
        appendKeyValue(teamStringBuilder,"trTypeValue", trainingDataMap.get("TrainingType"));
        var training = NumberUtils.toInt( trainingDataMap.get("TrainingType"), 0);
        appendKeyValue(teamStringBuilder,"trType",TrainingType.toString(training));

        if ((trainingDataMap.get("Morale") != null)
                && (trainingDataMap.get("SelfConfidence") != null)) {
            appendKeyValue(teamStringBuilder,"stamningValue", trainingDataMap.get("Morale"));
            appendKeyValue(teamStringBuilder,"stamning", TeamSpirit.toString(Integer.parseInt(trainingDataMap.get("Morale"))));
            appendKeyValue(teamStringBuilder,"sjalvfortroendeValue", trainingDataMap.get("SelfConfidence"));
            appendKeyValue(teamStringBuilder,"sjalvfortroende", TeamConfidence.toString(Integer.parseInt(trainingDataMap.get("SelfConfidence"))));
        } else {
            appendKeyValue(teamStringBuilder,"playingMatch", "true");
        }

        appendKeyValue(teamStringBuilder,"exper433",trainingDataMap.get("Experience433"));
        appendKeyValue(teamStringBuilder,"exper451",trainingDataMap.get("Experience451"));
        appendKeyValue(teamStringBuilder,"exper352",trainingDataMap.get("Experience352"));
        appendKeyValue(teamStringBuilder,"exper532",trainingDataMap.get("Experience532"));
        appendKeyValue(teamStringBuilder,"exper343",trainingDataMap.get("Experience343"));
        appendKeyValue(teamStringBuilder,"exper541",trainingDataMap.get("Experience541"));
        appendKeyValue(teamStringBuilder,"exper442",trainingDataMap.get("Experience442"));
        appendKeyValue(teamStringBuilder,"exper523", trainingDataMap.get("Experience523"));
        appendKeyValue(teamStringBuilder,"exper550", trainingDataMap.get("Experience550"));
        appendKeyValue(teamStringBuilder,"exper253", trainingDataMap.get("Experience253"));
    }

    /**
     * Create the world data.
     */
    public void createWorld(Map<String, String> clubDataMap,
                            Map<String, String> teamdetailsDataMap,
                            Map<String, String> trainingDataMap,
                            Map<String, String> worldDataMap) {
        xtraStringBuilder = new StringBuilder("[xtra]\n");
        appendKeyValue(xtraStringBuilder, "TrainingDate", worldDataMap.get("TrainingDate"));
        appendKeyValue(xtraStringBuilder, "EconomyDate", worldDataMap.get("EconomyDate"));
        appendKeyValue(xtraStringBuilder, "SeriesMatchDate", worldDataMap.get("SeriesMatchDate"));
        // "Daily" updates of next 7 Hattrick days
        appendKeyValue(xtraStringBuilder, "DailyUpdate1", worldDataMap.get("Sequence1"));
        appendKeyValue(xtraStringBuilder, "DailyUpdate2", worldDataMap.get("Sequence2"));
        appendKeyValue(xtraStringBuilder, "DailyUpdate3", worldDataMap.get("Sequence3"));
        // Don't take over the numbering of the chpp api to make it easier to work with loops
        appendKeyValue(xtraStringBuilder, "DailyUpdate4", worldDataMap.get("Sequence5"));
        appendKeyValue(xtraStringBuilder, "DailyUpdate5", worldDataMap.get("Sequence7"));
        appendKeyValue(xtraStringBuilder, "CountryId", worldDataMap.get("CountryID"));
        var currencyRate = worldDataMap.get("CurrencyRate");
        if (!StringUtils.isEmpty(currencyRate)) {
            currencyRate = currencyRate.replace(',', '.');
        }
        appendKeyValue(xtraStringBuilder, "CurrencyRate", currencyRate);
        appendKeyValue(xtraStringBuilder, "LogoURL", teamdetailsDataMap.get("LogoURL"));
        appendKeyValue(xtraStringBuilder, "HasPromoted", clubDataMap.get("HasPromoted"));
        appendKeyValue(xtraStringBuilder, "TrainerID", trainingDataMap.get("TrainerID"));
        appendKeyValue(xtraStringBuilder, "TrainerName", trainingDataMap.get("TrainerName"));
        appendKeyValue(xtraStringBuilder, "ArrivalDate", trainingDataMap.get("ArrivalDate"));
        appendKeyValue(xtraStringBuilder, "LeagueLevelUnitID", teamdetailsDataMap.get("LeagueLevelUnitID"));
    }

    public void createStaff(List<SafeInsertMap> staffList) {
        staffStringBuilder = new StringBuilder("[staff]\n");

        for (int i = 0; (staffList != null) && (i < staffList.size()); i++) {
            SafeInsertMap hash = staffList.get(i);

            appendKeyValue(staffStringBuilder,"staff"+i+"Name",hash.get("Name"));
            appendKeyValue(staffStringBuilder,"staff"+i+"StaffId",hash.get("StaffId"));
            appendKeyValue(staffStringBuilder,"staff"+i+"StaffType",hash.get("StaffType"));
            appendKeyValue(staffStringBuilder,"staff"+i+"StaffLevel",hash.get("StaffLevel"));
            appendKeyValue(staffStringBuilder,"staff"+i+"Cost",hash.get("Cost"));
        }
    }

    private static String getPlayerOrderForNextLineup(String position,
            Map<?, ?> map) {
        if (map != null) {
            String ret = (String) map.get(position);

            if (ret != null) {
                ret = ret.trim();
                if (!"null".equals(ret) && !ret.isEmpty()) {
                    return ret.trim();
                }
            }
        }
        return "0";
    }

    private static String getPlayerForNextLineup(String position, Map<?, ?> next) {
        if (next != null) {
            final Object ret = next.get(position);
            if (ret != null) {
                return ret.toString();
            }
        }
        return "0";
    }
}
