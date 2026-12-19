CREATE TABLE "piece_timings" (
	"piece_id" text PRIMARY KEY NOT NULL,
	"album" text NOT NULL,
	"movements" jsonb NOT NULL,
	"updated_at" timestamp with time zone DEFAULT now() NOT NULL
);
--> statement-breakpoint
ALTER TABLE "piece_timings" ADD CONSTRAINT "piece_timings_piece_id_pieces_id_fk" FOREIGN KEY ("piece_id") REFERENCES "public"."pieces"("id") ON DELETE cascade ON UPDATE no action;