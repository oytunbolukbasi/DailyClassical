ALTER TABLE "email_verification_codes" ADD COLUMN "password_hash" text;--> statement-breakpoint
ALTER TABLE "email_verification_codes" ADD COLUMN "contested" boolean DEFAULT false NOT NULL;