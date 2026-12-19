import Foundation

nonisolated struct AccountUser: Decodable, Sendable {
    let id: String
    let email: String
    /// Complimentary Premium granted to this account (testers, press).
    let premium: Bool
    /// Linked to Sign in with Apple.
    let apple: Bool
    /// Has a password (false for Sign in with Apple accounts that never set one).
    let password: Bool

    enum CodingKeys: String, CodingKey { case id, email, premium, apple, password }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decode(String.self, forKey: .id)
        email = try c.decode(String.self, forKey: .email)
        premium = try c.decodeIfPresent(Bool.self, forKey: .premium) ?? false
        apple = try c.decodeIfPresent(Bool.self, forKey: .apple) ?? false
        password = try c.decodeIfPresent(Bool.self, forKey: .password) ?? true
    }
}

nonisolated struct AuthResponse: Decodable, Sendable {
    let token: String
    let user: AccountUser
}

nonisolated struct RegisterResponse: Decodable, Sendable {
    let status: String
    let email: String
}

nonisolated struct FavouriteDTO: Decodable, Sendable {
    let pieceId: String
    let createdAt: Date
}

extension APIClient {
    /// Creates an unverified account and emails a 6-digit code; no session yet.
    func register(email: String, password: String, language: String) async throws -> RegisterResponse {
        try await send("v1/auth/register", method: "POST", body: ["email": email, "password": password], language: language)
    }

    /// The password typed at sign-up goes along: the server then confirms only that one, even if
    /// someone else registered the same address with another password meanwhile.
    func verifyEmail(email: String, code: String, password: String, language: String) async throws -> AuthResponse {
        try await send("v1/auth/verify", method: "POST", body: ["email": email, "code": code, "password": password], language: language)
    }

    func resendVerificationCode(email: String, language: String) async throws {
        let _: Empty = try await send("v1/auth/verify/resend", method: "POST", body: ["email": email], language: language)
    }

    func me(token: String) async throws -> AccountUser {
        struct R: Decodable { let user: AccountUser }
        let r: R = try await send("v1/me", method: "GET", token: token)
        return r.user
    }

    func login(email: String, password: String, language: String) async throws -> AuthResponse {
        try await send("v1/auth/login", method: "POST", body: ["email": email, "password": password], language: language)
    }

    /// Sign up or sign in with Apple: the identity token proves the user; the one-time code lets the
    /// server revoke the Apple link if the account is deleted.
    func signInWithApple(identityToken: String, authorizationCode: String?, language: String) async throws -> AuthResponse {
        var body = ["identityToken": identityToken]
        if let authorizationCode { body["authorizationCode"] = authorizationCode }
        return try await send("v1/auth/apple", method: "POST", body: body, language: language)
    }

    func requestPasswordReset(email: String, language: String) async throws {
        let _: Empty = try await send("v1/auth/password-reset", method: "POST", body: ["email": email], language: language)
    }

    /// Change of address, step 1: emails a code to the new address. Accounts with a password send it
    /// along; without one (Sign in with Apple) the code is enough.
    func requestEmailChange(to email: String, password: String?, token: String, language: String) async throws {
        var body = ["email": email]
        body["password"] = password
        let _: Empty = try await send("v1/me/email", method: "POST", body: body, language: language, token: token)
    }

    func resendEmailChangeCode(token: String, language: String) async throws {
        let _: Empty = try await send("v1/me/email/resend", method: "POST", body: [String: String](), language: language, token: token)
    }

    /// Step 2: the code from the new inbox; returns the account with its new address.
    func confirmEmailChange(code: String, token: String, language: String) async throws -> AccountUser {
        struct R: Decodable { let user: AccountUser }
        let r: R = try await send("v1/me/email/confirm", method: "POST", body: ["code": code], language: language, token: token)
        return r.user
    }

    func deleteAccount(token: String) async throws {
        let _: Empty = try await send("v1/me", method: "DELETE", token: token)
    }

    func favourites(token: String) async throws -> [FavouriteDTO] {
        struct R: Decodable { let favourites: [FavouriteDTO] }
        let r: R = try await send("v1/favourites", method: "GET", token: token)
        return r.favourites
    }

    func setFavourite(_ pieceId: String, _ on: Bool, token: String) async throws {
        let _: Empty = try await send("v1/favourites/\(pieceId)", method: on ? "PUT" : "DELETE", token: token)
    }

    /// Listening Paths progress (PathStore). PUT adds steps and answers with everything the account has.
    private struct PathSteps: Codable, Sendable { let steps: [PathStepDTO] }

    func pathProgress(adding steps: [PathStepDTO], token: String) async throws -> [PathStepDTO] {
        let r: PathSteps = steps.isEmpty
            ? try await send("v1/path-progress", method: "GET", token: token)
            : try await send("v1/path-progress", method: "PUT", body: PathSteps(steps: steps), token: token)
        return r.steps
    }

    /// `item`: "beethoven" (the whole path) or "beethoven/3" (one step).
    func removePathProgress(_ item: String, token: String) async throws {
        let _: Empty = try await send("v1/path-progress/\(item)", method: "DELETE", token: token)
    }

    // MARK: Plumbing

    nonisolated struct Empty: Decodable {}

    private func send<T: Decodable>(
        _ path: String, method: String, body: (any Encodable & Sendable)? = nil, language: String = "en", token: String? = nil
    ) async throws -> T {
        var request = URLRequest(url: baseURL.appending(path: path))
        request.httpMethod = method
        request.setValue(language, forHTTPHeaderField: "Accept-Language")
        if let token { request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization") }
        if let body {
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.httpBody = try JSONEncoder().encode(body)
        }
        let (data, response): (Data, URLResponse)
        do { (data, response) = try await session.data(for: request) } catch { throw APIError.offline }
        try Self.check(response, data: data)
        if T.self == Empty.self { return Empty() as! T }
        return try Self.decode(T.self, from: data)
    }
}
