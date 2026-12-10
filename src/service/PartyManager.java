package service;

import model.characters.Hero;
import service.party.SquadFormationHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

public class PartyManager {
    public enum SortCriteria {
        NAME("NAME"),
        LEVEL("LEVEL"),
        ATTACK("ATK"),
        RARITY("RARITY");

        private final String label;
        SortCriteria(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public static final int MAX_PARTY_SIZE = 5;
    public static final int MAX_INACTIVE_SIZE = 5;

    private final List<Hero> activeParty = new CopyOnWriteArrayList<>();
    private final List<Hero> inactiveParty = new CopyOnWriteArrayList<>();
    private int activeIndex = 0;

    // Sorting & Searching state + Cached Filtered View
    private SortCriteria currentSortCriteria = SortCriteria.RARITY;
    private boolean sortAscending = false;
    private String searchQuery = "";
    private List<Hero> cachedFilteredHeroes = Collections.emptyList();
    private volatile boolean inventoryCacheDirty = true;
    private int cachedSourceSize = -1;

    public boolean addHeroToParty(Hero hero) {
        if (hero == null) return false;
        if (hero.isVanguardEligible()) {
            if (activeParty.size() >= MAX_PARTY_SIZE || activeParty.contains(hero)) return false;
            return activeParty.add(hero);
        } else {
            if (inactiveParty.size() >= MAX_INACTIVE_SIZE || inactiveParty.contains(hero)) return false;
            return inactiveParty.add(hero);
        }
    }

    public boolean isInAnyParty(Hero hero) {
        return activeParty.contains(hero) || inactiveParty.contains(hero);
    }

    public int getHeroSlotIndex(Hero hero) {
        if (hero == null) return -1;
        int actIdx = activeParty.indexOf(hero);
        if (actIdx >= 0) return actIdx;
        int supIdx = inactiveParty.indexOf(hero);
        if (supIdx >= 0) return 5 + supIdx;
        return -1;
    }

    public void replacePartyMember(int slotIndex, Hero newHero) {
        assignHeroToSlot(slotIndex, newHero);
    }

    /** Assigns only to the requested role-compatible slot; it never redirects a hero to another squad. */
    public synchronized boolean assignHeroToSlot(int slotIndex, Hero hero) {
        if (hero == null || slotIndex < 0 || slotIndex > 9) return false;
        boolean activeSlot = slotIndex < 5;
        if (hero.isVanguardEligible() != activeSlot) return false;
        List<Hero> destination = activeSlot ? activeParty : inactiveParty;
        int index = activeSlot ? slotIndex : slotIndex - 5;
        if (index > destination.size()) return false; // Compact formations only allow the next open slot.
        int oldIndex = destination.indexOf(hero);
        if (oldIndex == index) return true;
        if (oldIndex >= 0) {
            if (index >= destination.size()) return false;
            Hero previouslyActive = getActiveHero();
            Collections.swap(destination, oldIndex, index);
            activeIndex = Math.max(0, activeParty.indexOf(previouslyActive));
            return true;
        }
        if (isInAnyParty(hero)) return false;
        if (destination.size() >= (activeSlot ? MAX_PARTY_SIZE : MAX_INACTIVE_SIZE)) return false;
        if (index == destination.size()) destination.add(hero);
        else destination.set(index, hero);
        invalidateInventoryCache();
        return true;
    }

    public boolean unequipSlot(int slotIndex) {
        if (slotIndex >= 0 && slotIndex < activeParty.size()) {
            if (activeParty.size() <= 1) return false; // Keep at least 1 Active DPS
            int selectedHeroIndex = activeIndex;
            activeParty.remove(slotIndex);
            if (slotIndex < selectedHeroIndex) activeIndex = selectedHeroIndex - 1;
            else if (slotIndex == selectedHeroIndex) activeIndex = Math.min(slotIndex, activeParty.size() - 1);
            else activeIndex = selectedHeroIndex;
            return true;
        } else if (slotIndex >= 5 && (slotIndex - 5) < inactiveParty.size()) {
            inactiveParty.remove(slotIndex - 5);
            return true;
        }
        return false;
    }

    public boolean unequipHero(Hero hero) {
        int slot = getHeroSlotIndex(hero);
        return slot >= 0 && unequipSlot(slot);
    }

    public String validateDismissHero(Hero hero, List<Hero> ownedHeroes) {
        if (hero == null) return "Pilih Hero terlebih dahulu.";
        if (ownedHeroes == null || ownedHeroes.size() <= 1) {
            return "Tidak dapat menghapus satu-satunya Hero di Inventory!";
        }
        if (activeParty.contains(hero) && activeParty.size() <= 1) {
            return "Tidak dapat menghapus Hero terakhir di Active DPS Squad!\nPasang DPS pengganti terlebih dahulu.";
        }
        if (hero.isVanguardEligible()) {
            int vanguardCount = 0;
            for (Hero h : ownedHeroes) {
                if (h.isVanguardEligible()) vanguardCount++;
            }
            if (vanguardCount <= 1) {
                return "Tidak dapat menghapus satu-satunya Hero Attacker (Vanguard)!";
            }
        }
        return null;
    }

    public boolean dismissHero(Hero hero, PlayerProfile profile) {
        if (profile == null || !profile.getOwnedHeroes().contains(hero)
                || validateDismissHero(hero, profile.getOwnedHeroes()) != null) {
            return false;
        }
        int refund = hero.getDismissRefund();
        int removedActiveIndex = activeParty.indexOf(hero);
        int selectedIndex = activeIndex;
        if (!profile.removeHero(hero)) return false;
        activeParty.remove(hero);
        inactiveParty.remove(hero);
        if (removedActiveIndex >= 0 && removedActiveIndex < selectedIndex) activeIndex = selectedIndex - 1;
        else if (removedActiveIndex == selectedIndex) activeIndex = Math.min(removedActiveIndex, activeParty.size() - 1);
        else activeIndex = Math.min(selectedIndex, activeParty.size() - 1);
        activeIndex = Math.max(0, activeIndex);
        profile.addCredits(refund);
        invalidateInventoryCache();
        return true;
    }

    public boolean upgradeHero(Hero hero, PlayerProfile profile) {
        if (hero == null || profile == null) return false;
        if (!profile.spendCredits(hero.getUpgradeCost())) return false;
        hero.levelUpManual();
        invalidateInventoryCache();
        return true;
    }

    public boolean renameHero(Hero hero, String newName) {
        if (hero == null || !hero.setName(newName)) return false;
        invalidateInventoryCache();
        return true;
    }

    public List<Hero> searchHeroes(List<Hero> source, String query) {
        if (source == null || source.isEmpty()) return Collections.emptyList();
        if (query == null || query.isBlank()) return new ArrayList<>(source);

        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Hero> matched = new ArrayList<>(source.size());
        for (Hero h : source) {
            if (h.getName().toLowerCase(Locale.ROOT).contains(q)
                    || h.getRole().toLowerCase(Locale.ROOT).contains(q)
                    || h.getSubRole().toLowerCase(Locale.ROOT).contains(q)
                    || h.getRarity().toLowerCase(Locale.ROOT).contains(q)) {
                matched.add(h);
            }
        }
        return matched;
    }

    public List<Hero> sortHeroes(List<Hero> source, SortCriteria criteria, boolean ascending) {
        if (source == null || source.isEmpty()) return Collections.emptyList();
        List<Hero> sorted = new ArrayList<>(source);
        Comparator<Hero> cmp;
        switch (criteria) {
            case NAME:
                cmp = Comparator.comparing(Hero::getName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparingInt(Hero::getLevel)
                        .thenComparingInt(Hero::getRarityRank);
                break;
            case LEVEL:
                cmp = Comparator.comparingInt(Hero::getLevel)
                        .thenComparingInt(Hero::getRarityRank)
                        .thenComparingInt(Hero::getAttack)
                        .thenComparing(Hero::getName, String.CASE_INSENSITIVE_ORDER);
                break;
            case ATTACK:
                cmp = Comparator.comparingInt(Hero::getAttack)
                        .thenComparingInt(Hero::getLevel)
                        .thenComparingInt(Hero::getRarityRank)
                        .thenComparing(Hero::getName, String.CASE_INSENSITIVE_ORDER);
                break;
            case RARITY:
            default:
                cmp = Comparator.comparingInt(Hero::getRarityRank)
                        .thenComparingInt(Hero::getLevel)
                        .thenComparingInt(Hero::getAttack)
                        .thenComparing(Hero::getName, String.CASE_INSENSITIVE_ORDER);
                break;
        }
        sorted.sort(ascending ? cmp : cmp.reversed());
        return sorted;
    }

    public synchronized List<Hero> getFilteredAndSortedHeroes(List<Hero> ownedHeroes) {
        if (ownedHeroes == null) return Collections.emptyList();
        if (inventoryCacheDirty || ownedHeroes.size() != cachedSourceSize) {
            List<Hero> filtered = searchHeroes(ownedHeroes, searchQuery);
            List<Hero> sorted = sortHeroes(filtered, currentSortCriteria, sortAscending);
            cachedFilteredHeroes = Collections.unmodifiableList(sorted);
            cachedSourceSize = ownedHeroes.size();
            inventoryCacheDirty = false;
        }
        return cachedFilteredHeroes;
    }

    public synchronized void invalidateInventoryCache() {
        this.inventoryCacheDirty = true;
    }

    public synchronized void setSortCriteria(SortCriteria criteria) {
        if (criteria == null) return;
        if (this.currentSortCriteria == criteria) {
            this.sortAscending = !this.sortAscending;
        } else {
            this.currentSortCriteria = criteria;
            this.sortAscending = (criteria == SortCriteria.NAME);
        }
        this.inventoryCacheDirty = true;
    }

    public synchronized void toggleSortDirection() {
        this.sortAscending = !this.sortAscending;
        this.inventoryCacheDirty = true;
    }

    public synchronized void setSearchQuery(String query) {
        String normalized = (query == null) ? "" : query.trim();
        if (!this.searchQuery.equals(normalized)) {
            this.searchQuery = normalized;
            this.inventoryCacheDirty = true;
        }
    }

    public synchronized void clearSearchQuery() {
        if (!this.searchQuery.isEmpty()) {
            this.searchQuery = "";
            this.inventoryCacheDirty = true;
        }
    }

    public synchronized void resetForProfileLoad() {
        activeParty.clear();
        inactiveParty.clear();
        activeIndex = 0;
        searchQuery = "";
        inventoryCacheDirty = true;
    }

    public synchronized void loadFormation(List<Hero> active, List<Hero> inactive) {
        loadFormation(active, inactive, 0);
    }

    public synchronized void loadFormation(List<Hero> active, List<Hero> inactive, int selectedActiveIndex) {
        activeParty.clear();
        inactiveParty.clear();
        if (active != null) for (Hero hero : active) addHeroToParty(hero);
        if (inactive != null) for (Hero hero : inactive) addHeroToParty(hero);
        activeIndex = activeParty.isEmpty() ? 0 : Math.max(0, Math.min(selectedActiveIndex, activeParty.size() - 1));
        if (!activeParty.isEmpty() && !activeParty.get(activeIndex).isAlive()) {
            for (int i = 0; i < activeParty.size(); i++) {
                if (activeParty.get(i).isAlive()) { activeIndex = i; break; }
            }
        }
        inventoryCacheDirty = true;
    }

    public void tickAllCooldowns() {
        for (Hero c : activeParty) c.tickCooldown();
        for (Hero c : inactiveParty) c.tickCooldown();
    }

    public void switchHero(int index) {
        if (index >= 0 && index < activeParty.size()) {
            Hero current = getActiveHero();
            Hero next = activeParty.get(index);
            if (next != null && next.isAlive() && index != activeIndex) {
                SquadFormationHelper.transferPositionAndBuffs(current, next);
                this.activeIndex = index;
            }
        }
    }

    public Hero getActiveHero() {
        if (activeParty.isEmpty()) return null;
        if (activeIndex >= activeParty.size()) activeIndex = 0;
        Hero current = activeParty.get(activeIndex);
        if (current != null && !current.isAlive()) {
            for (int i = 0; i < activeParty.size(); i++) {
                Hero candidate = activeParty.get(i);
                if (candidate != null && candidate.isAlive()) {
                    candidate.setX(current.getX());
                    candidate.setY(current.getY());
                    activeIndex = i;
                    return candidate;
                }
            }
        }
        return current;
    }

    public boolean isAllPartyDead() {
        if (activeParty.isEmpty()) return true;
        for (Hero c : activeParty) {
            if (c.isAlive()) return false;
        }
        return true;
    }

    public void reviveAllParty() {
        for (Hero c : activeParty) c.reviveFull();
        for (Hero c : inactiveParty) c.reviveFull();
    }

    public List<Hero> getActiveParty() { return activeParty; }
    public List<Hero> getInactiveParty() { return inactiveParty; }
    public int getActiveIndex() { return activeIndex; }
    public SortCriteria getCurrentSortCriteria() { return currentSortCriteria; }
    public boolean isSortAscending() { return sortAscending; }
    public String getSearchQuery() { return searchQuery; }
}
