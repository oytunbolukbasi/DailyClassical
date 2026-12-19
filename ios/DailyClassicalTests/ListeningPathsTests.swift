import Foundation
import Testing
@testable import DailyClassical

/// Dinleme Yolları (1.8): progress, the account sync, the Premium gate, the Today capsule and the
/// reminder's days.
@MainActor
struct ListeningPathsTests {
    private func defaults() -> UserDefaults {
        let name = "paths-test-\(UUID().uuidString)"
        let d = UserDefaults(suiteName: name)!
        d.removePersistentDomain(forName: name)
        return d
    }

    private func store(_ d: UserDefaults? = nil) async -> PathStore {
        let s = PathStore(defaults: d ?? defaults())
        await s.reload(language: "en")
        return s
    }

    // MARK: Content

    @Test(arguments: ["en", "tr", "de"]) func everyLanguageHasTheSamePaths(code: String) throws {
        let paths = try FeatureFixtures.load(PathsResponse.self, "paths", code).paths
        let english = try FeatureFixtures.load(PathsResponse.self, "paths", "en").paths
        #expect(paths.count == 8)
        #expect(paths.map(\.id) == english.map(\.id))
        #expect(paths.map { $0.steps.map(\.pieceId) } == english.map { $0.steps.map(\.pieceId) })
        #expect(paths.filter(\.free).map(\.id) == ["ilk"])
        #expect(paths.allSatisfy { $0.steps.allSatisfy { !$0.teaser.isEmpty && !$0.bridge.isEmpty && $0.spotifyUrl != nil } })
    }

    // MARK: Progress

    @Test func progressIsKeptAndTheLastStepCompletes() async throws {
        let d = defaults(), s = await store(d)
        let path = try #require(s.freePath)
        for i in path.steps.indices { #expect(s.markListened(path.id, i) == (i == path.steps.count - 1)) }
        #expect(s.isComplete(path))
        #expect(s.running == nil)
        let again = await store(d)
        #expect(again.doneCount(path.id) == path.steps.count)
        again.reset(path.id)
        #expect(again.doneCount(path.id) == 0)
        #expect(!again.hasStartedAny)
    }

    // MARK: Premium

    @Test func onlyTheFirstStepIsFreeOutsideTheFreePath() async throws {
        let s = await store(), content = ContentStore()
        let free = try #require(s.freePath), other = try #require(s.path("beethoven"))
        #expect(free.steps.indices.allSatisfy { !s.isLocked(free, $0, premium: false, content: content) })
        #expect(!s.isLocked(other, 0, premium: false, content: content))
        #expect(s.isLocked(other, 1, premium: false, content: content))
        #expect(!s.isLocked(other, 1, premium: true, content: content))
    }

    // MARK: Today capsule

    @Test func theFreePathIsOfferedSevenDaysToNewReadersAndThreeToOthers() async {
        let now = Date.now, day = 86_400.0
        let new = PathStore.introEnd(existingReader: false, now: now), old = PathStore.introEnd(existingReader: true, now: now)
        #expect(Calendar.current.dateComponents([.day], from: Calendar.current.startOfDay(for: now), to: new).day == 7)
        #expect(Calendar.current.dateComponents([.day], from: Calendar.current.startOfDay(for: now), to: old).day == 3)
        let d = defaults()
        d.set(true, forKey: "hasCompletedOnboarding")
        let s = await store(d)
        #expect(s.showsIntro(now: now))
        #expect(!s.showsIntro(now: now.addingTimeInterval(4 * day)))
        s.open("beethoven")
        #expect(!s.showsIntro(now: now))
    }

    // MARK: Account

    @Test func stepsFromBeforeTheAccountAreSent() async {
        let s = await store()
        s.markListened("beethoven", 0)
        s.prepareSync(for: "a")
        #expect(s.pendingSteps.map(\.step) == [1])
        let sent = s.pendingSteps
        s.apply(remote: sent + [PathStepDTO(pathId: "ilk", step: 1, day: "2026-12-01")], sent: sent)
        #expect(s.pendingSteps.isEmpty)
        #expect(s.isListened("beethoven", 0) && s.isListened("ilk", 0))
    }

    @Test func aStepTakenBackLeavesTheAccountToo() async {
        let s = await store()
        s.markListened("beethoven", 0)
        s.prepareSync(for: "a")
        let sent = s.pendingSteps
        s.undo("beethoven", 0)  // while the request is on its way
        s.apply(remote: sent, sent: sent)
        #expect(!s.isListened("beethoven", 0))
        #expect(s.pendingRemovals == ["beethoven/1"])
        s.markListened("beethoven", 0)
        #expect(s.pendingRemovals.isEmpty)
    }

    @Test func aStepMarkedMeanwhileStays() async {
        let s = await store()
        s.markListened("beethoven", 0)
        s.prepareSync(for: "a")
        let sent = s.pendingSteps
        s.markListened("beethoven", 1)
        s.apply(remote: sent, sent: sent)
        #expect(s.isListened("beethoven", 1))
        #expect(s.pendingSteps.map(\.step) == [2])
    }

    @Test func aResetIsSentAndDoesNotComeBack() async {
        let s = await store()
        s.markListened("beethoven", 0)
        s.prepareSync(for: "a")
        let sent = s.pendingSteps
        s.apply(remote: sent, sent: sent)
        s.reset("beethoven")
        #expect(s.pendingRemovals == ["beethoven"])
        s.apply(remote: sent, sent: [])
        #expect(s.doneCount("beethoven") == 0)
    }

    @Test func anotherAccountDoesNotInheritSyncedSteps() async {
        let s = await store()
        s.markListened("beethoven", 0)
        s.prepareSync(for: "a")
        let sent = s.pendingSteps
        s.apply(remote: sent, sent: sent)
        s.markListened("beethoven", 1)  // after signing out: this device's own
        s.prepareSync(for: "b")
        #expect(!s.isListened("beethoven", 0))
        #expect(s.isListened("beethoven", 1))
    }

    @Test func afterDeletingTheAccountTheProgressStaysHere() async {
        let s = await store()
        s.markListened("beethoven", 0)
        s.prepareSync(for: "a")
        let sent = s.pendingSteps
        s.apply(remote: sent, sent: sent)
        s.accountDeleted()
        s.prepareSync(for: "b")
        #expect(s.isListened("beethoven", 0))
        #expect(s.pendingSteps.count == 1)
    }

    // MARK: Reminder

    @Test func remindersStartTheNextDayAndStopAfterAFew() throws {
        let cal = Calendar.current
        let noon = try #require(cal.date(bySettingHour: 12, minute: 0, second: 0, of: .now))
        let after = { (n: Int) in cal.date(byAdding: .day, value: n, to: noon)! }
        // Listened today: tomorrow and the two days after it.
        let days = PathReminder.days(lastListened: noon, hour: 20, minute: 0, now: noon)
        #expect(days.count == 3)
        #expect(cal.isDate(days[0], inSameDayAs: after(1)))
        // Two days later, nothing listened since: today and no further.
        #expect(PathReminder.days(lastListened: noon, hour: 20, minute: 0, now: after(3)).count == 1)
        #expect(PathReminder.days(lastListened: noon, hour: 20, minute: 0, now: after(4)).isEmpty)
        // Started, nothing listened yet: tonight still counts.
        #expect(PathReminder.days(lastListened: nil, hour: 20, minute: 0, now: noon).count == 4)
    }

    @Test func reminderTexts() async throws {
        let tr = try FeatureFixtures.load(PathsResponse.self, "paths", "tr").paths
        let path = try #require(tr.first { $0.id == "beethoven" })
        let a = PathReminder.text(path: path, step: 1, second: false, language: "tr")
        #expect(a.title == "Sıradaki adım hazır")
        #expect(a.body == "Beethoven’a giriş, 2. adım: 5. Senfoni, I. bölüm. 7 dakika.")
        #expect(a.userInfo["link"] as? String == "dailyclassical://paths/beethoven/2")
        let b = PathReminder.text(path: path, step: 1, second: true, language: "tr")
        #expect(b.title == "7 dakikanız var mı?")
        #expect(b.body == "Dört nota, koca bir bölüm. Beethoven’a giriş, 2. adım.")
    }

    // MARK: Dates

    @Test func datesFollowTheAppLanguage() {
        #expect(PathCopy.dayLabel("2026-01-18", locale: Locale(identifier: "tr")) == "18 Ocak")
        #expect(PathCopy.dayLabel("2026-01-18", locale: Locale(identifier: "de")) == "18. Januar")
        #expect(PathCopy.span(["2026-01-18"], locale: Locale(identifier: "en")) == PathCopy.dayLabel("2026-01-18", locale: Locale(identifier: "en")))
    }
}
