import Testing
@testable import DailyClassical

/// Which steps Apple hears of when the Meta SDK doesn't run (AdAttribution, "Apple's report").
struct AdAttributionTests {
    private func news(_ step: AdAttribution.Step, _ reported: Int?, onboarded: Bool = false, readPiece: Bool = false) -> Bool {
        AdAttribution.isNews(step, reported: reported, onboarded: onboarded, readPiece: readPiece)
    }

    @Test func aNewInstallReportsEachStepOnce() {
        #expect(news(.opened, nil))
        #expect(!news(.opened, 1))
        #expect(news(.onboarded, 1, onboarded: true))
        #expect(news(.readPiece, 10, onboarded: true))
        #expect(!news(.readPiece, 20, onboarded: true))
    }

    @Test func stepsNeverGoDown() {
        #expect(!news(.opened, 20, onboarded: true))
        #expect(!news(.onboarded, 20, onboarded: true))
    }

    @Test("an install from before 1.8 keeps what the SDK reported")
    func updatedInstall() {
        #expect(!news(.opened, nil, onboarded: true))
        #expect(!news(.readPiece, nil, onboarded: true, readPiece: true))
        #expect(news(.readPiece, nil, onboarded: true))
    }

    /// Meta's schema in Events Manager: a change on one side only would misreport installs.
    @Test func theValuesAreMetasSchema() {
        #expect([AdAttribution.Step.opened, .onboarded, .readPiece].map(\.rawValue) == [1, 10, 20])
    }
}
