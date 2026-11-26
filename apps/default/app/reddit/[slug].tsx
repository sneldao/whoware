import { theme } from "@/lib/theme";
import { getRedditDossier, REDDIT_COMMUNITY_URL } from "@/lib/reddit-dossiers";
import { Link, useLocalSearchParams } from "expo-router";
import { useState } from "react";
import { Linking, Pressable, ScrollView, StyleSheet, Text, View } from "react-native";
import { useSafeAreaInsets } from "react-native-safe-area-context";

export default function RedditDossierScreen() {
  const { slug } = useLocalSearchParams<{ slug: string }>();
  const dossier = getRedditDossier(slug);
  const insets = useSafeAreaInsets();
  const [revealed, setRevealed] = useState(false);

  return (
    <View style={styles.root}>
      <ScrollView
        style={styles.scroll}
        contentInsetAdjustmentBehavior="automatic"
        contentContainerStyle={[
          styles.content,
          { paddingTop: insets.top + 22, paddingBottom: insets.bottom + 32 },
        ]}
      >
        {!dossier ? (
          <View style={styles.card}>
            <Text selectable style={styles.eyebrow}>Reddit archive bridge</Text>
            <Text selectable style={styles.title}>Unknown file</Text>
            <Text selectable style={styles.body}>
              This dossier is not in the first Reddit archive bridge. Return to the current room or browse the web archive.
            </Text>
            <InternalLinks />
          </View>
        ) : (
          <>
            <View style={styles.hero}>
              <Text selectable style={styles.eyebrow}>Reddit archive bridge</Text>
              <Text selectable style={styles.title}>WhoWare file {String(dossier.episodeNumber).padStart(3, "0")}</Text>
              <Text selectable style={styles.subtitle}>
                A spoiler-aware dossier for the Reddit daily room. Reveal it only after solving — or if you deliberately choose the answer.
              </Text>
            </View>

            <View style={styles.card}>
              <View style={styles.metaRow}>
                <MetaPill label={dossier.difficulty} />
                <MetaPill label={revealed ? dossier.era : "era sealed"} />
                <MetaPill label={revealed ? dossier.region : "region sealed"} />
              </View>

              {revealed ? (
                <>
                  <Text selectable style={styles.figureName}>{dossier.figureName}</Text>
                  <Text selectable style={styles.summary}>{dossier.summary}</Text>
                </>
              ) : (
                <>
                  <Text selectable style={styles.sealedTitle}>Identity sealed</Text>
                  <Text selectable style={styles.body}>
                    The Reddit edition owns the daily communal solve. This page adds the archival payoff after the room has answered.
                  </Text>
                  <Pressable style={styles.revealButton} onPress={() => setRevealed(true)}>
                    <Text style={styles.revealButtonText}>Reveal archived dossier</Text>
                  </Pressable>
                </>
              )}
            </View>

            <View style={styles.card}>
              <Text selectable style={styles.sectionTitle}>Continue the loop</Text>
              <Text selectable style={styles.body}>
                Reddit is where the daily file is played and discussed. The web archive is where the solved room becomes context, collection, and eventually community direction.
              </Text>
              <View style={styles.actionColumn}>
                <Pressable style={styles.primaryAction} onPress={() => void Linking.openURL(REDDIT_COMMUNITY_URL)}>
                  <Text style={styles.primaryActionText}>Open the Reddit community</Text>
                </Pressable>
                <InternalLinks />
              </View>
            </View>

            <View style={styles.noteCard}>
              <Text selectable style={styles.noteText}>
                Bridge status: episode content is linked by stable Reddit slug. Shared progression, synchronized daily identity, and voting are later flywheel phases.
              </Text>
            </View>
          </>
        )}
      </ScrollView>
    </View>
  );
}

function InternalLinks() {
  return (
    <View style={styles.internalLinks}>
      <Link href="/" asChild>
        <Pressable style={styles.secondaryAction}>
          <Text style={styles.secondaryActionText}>Play today’s web room</Text>
        </Pressable>
      </Link>
      <Link href="/archive" asChild>
        <Pressable style={styles.secondaryAction}>
          <Text style={styles.secondaryActionText}>Browse the web archive</Text>
        </Pressable>
      </Link>
    </View>
  );
}

function MetaPill({ label }: { label: string }) {
  return (
    <View style={styles.metaPill}>
      <Text style={styles.metaPillText}>{label}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  root: {
    flex: 1,
    backgroundColor: theme.canvas,
  },
  scroll: {
    flex: 1,
  },
  content: {
    paddingHorizontal: 22,
    gap: 16,
  },
  hero: {
    gap: 8,
  },
  eyebrow: {
    color: theme.accentAlpha70,
    fontSize: 11,
    fontWeight: "900",
    letterSpacing: 1.4,
    textTransform: "uppercase",
  },
  title: {
    color: theme.ink,
    fontSize: 30,
    fontWeight: "900",
    letterSpacing: -0.7,
  },
  subtitle: {
    color: theme.inkAlpha60,
    fontSize: 14,
    lineHeight: 22,
  },
  card: {
    gap: 14,
    padding: 18,
    borderRadius: 22,
    borderCurve: "continuous",
    backgroundColor: theme.inkAlpha4,
    borderWidth: 1,
    borderColor: theme.inkAlpha8,
  },
  metaRow: {
    flexDirection: "row",
    flexWrap: "wrap",
    gap: 8,
  },
  metaPill: {
    paddingHorizontal: 9,
    paddingVertical: 5,
    borderRadius: 999,
    backgroundColor: theme.accentAlpha10,
    borderWidth: 1,
    borderColor: theme.accentAlpha20,
  },
  metaPillText: {
    color: theme.accent,
    fontSize: 10,
    fontWeight: "800",
    letterSpacing: 0.8,
    textTransform: "uppercase",
  },
  sealedTitle: {
    color: theme.ink,
    fontSize: 22,
    fontWeight: "900",
  },
  figureName: {
    color: theme.ink,
    fontSize: 26,
    fontWeight: "900",
    letterSpacing: -0.4,
  },
  summary: {
    color: theme.inkAlpha72,
    fontSize: 15,
    lineHeight: 24,
  },
  body: {
    color: theme.inkAlpha60,
    fontSize: 14,
    lineHeight: 22,
  },
  revealButton: {
    alignItems: "center",
    paddingVertical: 13,
    borderRadius: 16,
    borderCurve: "continuous",
    backgroundColor: theme.accent,
  },
  revealButtonText: {
    color: theme.inkOnAccent,
    fontSize: 13,
    fontWeight: "900",
    letterSpacing: 0.4,
    textTransform: "uppercase",
  },
  sectionTitle: {
    color: theme.ink,
    fontSize: 17,
    fontWeight: "900",
  },
  actionColumn: {
    gap: 10,
  },
  internalLinks: {
    gap: 10,
  },
  primaryAction: {
    alignItems: "center",
    paddingVertical: 13,
    borderRadius: 16,
    borderCurve: "continuous",
    backgroundColor: theme.accentAlpha18,
    borderWidth: 1,
    borderColor: theme.accentAlpha35,
  },
  primaryActionText: {
    color: theme.accent,
    fontSize: 13,
    fontWeight: "900",
  },
  secondaryAction: {
    alignItems: "center",
    paddingVertical: 12,
    borderRadius: 16,
    borderCurve: "continuous",
    backgroundColor: theme.inkAlpha6,
    borderWidth: 1,
    borderColor: theme.inkAlpha10,
  },
  secondaryActionText: {
    color: theme.inkAlpha72,
    fontSize: 13,
    fontWeight: "800",
  },
  noteCard: {
    padding: 14,
    borderRadius: 18,
    borderCurve: "continuous",
    backgroundColor: theme.accentAlpha6,
    borderWidth: 1,
    borderColor: theme.accentAlpha12,
  },
  noteText: {
    color: theme.inkAlpha50,
    fontSize: 12,
    lineHeight: 19,
  },
});
