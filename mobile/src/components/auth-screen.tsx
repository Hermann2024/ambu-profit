import { LinearGradient } from "expo-linear-gradient";
import { ActivityIndicator, Image, KeyboardAvoidingView, Platform, Pressable, StyleSheet, Text, TextInput, View } from "react-native";
import { getApiBaseUrl } from "../services/api";
import { uiStyles } from "./ui";

export function AuthScreen({
  email,
  password,
  statusMessage,
  loginLoading,
  onEmailChange,
  onPasswordChange,
  onSubmit
}: {
  email: string;
  password: string;
  statusMessage: string | null;
  loginLoading: boolean;
  onEmailChange: (value: string) => void;
  onPasswordChange: (value: string) => void;
  onSubmit: () => void;
}) {
  return (
    <KeyboardAvoidingView behavior={Platform.OS === "ios" ? "padding" : undefined} style={uiStyles.screen}>
      <View style={styles.authShell}>
        <LinearGradient colors={["#0c2f84", "#081842"]} style={styles.heroCard}>
          <View style={styles.heroHeader}>
            <Image source={require("../../assets/profitambu-logo.png")} style={styles.heroLogo} resizeMode="contain" />
            <View style={styles.heroCopy}>
              <Text style={styles.eyebrow}>Application mobile iOS et Android</Text>
              <Text style={styles.heroTitle}>ProfitAmbu Mobile</Text>
              <Text style={styles.heroSubtitle}>
                Connecte-toi pour charger les routes protegees du dashboard, du dispatch et du checkout.
              </Text>
            </View>
          </View>
        </LinearGradient>

        <View style={styles.authCard}>
          <Text style={styles.sectionTitle}>Connexion securisee</Text>
          <TextInput
            autoCapitalize="none"
            autoCorrect={false}
            keyboardType="email-address"
            onChangeText={onEmailChange}
            placeholder="owner@profitambu.fr"
            placeholderTextColor="#6883ab"
            style={styles.input}
            value={email}
          />
          <TextInput
            autoCapitalize="none"
            autoCorrect={false}
            onChangeText={onPasswordChange}
            placeholder="Mot de passe"
            placeholderTextColor="#6883ab"
            secureTextEntry
            style={styles.input}
            value={password}
          />
          <Pressable disabled={loginLoading} onPress={onSubmit} style={styles.loginButton}>
            {loginLoading ? <ActivityIndicator color="#04182f" /> : <Text style={styles.loginButtonText}>Se connecter</Text>}
          </Pressable>
          <Text style={styles.authHint}>API: {getApiBaseUrl()}</Text>
          {statusMessage ? (
            <View style={uiStyles.statusBanner}>
              <Text style={uiStyles.statusText}>{statusMessage}</Text>
            </View>
          ) : null}
        </View>
      </View>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  authShell: {
    flex: 1,
    justifyContent: "center",
    padding: 18,
    gap: 16
  },
  heroCard: {
    borderRadius: 28,
    padding: 20,
    gap: 18
  },
  heroHeader: {
    flexDirection: "row",
    gap: 14,
    alignItems: "center"
  },
  heroLogo: {
    width: 88,
    height: 88,
    borderRadius: 22
  },
  heroCopy: {
    flex: 1,
    gap: 6
  },
  eyebrow: {
    color: "#9fcbff",
    fontSize: 12,
    fontWeight: "700",
    textTransform: "uppercase",
    letterSpacing: 0.8
  },
  heroTitle: {
    color: "#ffffff",
    fontSize: 28,
    fontWeight: "800"
  },
  heroSubtitle: {
    color: "#d9e7ff",
    fontSize: 14,
    lineHeight: 20
  },
  authCard: {
    borderRadius: 24,
    padding: 18,
    backgroundColor: "#0a1731",
    borderWidth: 1,
    borderColor: "rgba(149, 178, 218, 0.16)",
    gap: 14
  },
  sectionTitle: {
    color: "#ffffff",
    fontSize: 18,
    fontWeight: "800"
  },
  input: {
    borderRadius: 16,
    paddingHorizontal: 14,
    paddingVertical: 14,
    backgroundColor: "rgba(255,255,255,0.05)",
    borderWidth: 1,
    borderColor: "rgba(149, 178, 218, 0.16)",
    color: "#ffffff"
  },
  loginButton: {
    borderRadius: 16,
    paddingVertical: 15,
    alignItems: "center",
    backgroundColor: "#7dff94"
  },
  loginButtonText: {
    color: "#03203d",
    fontWeight: "800"
  },
  authHint: {
    color: "#8ca7ca",
    fontSize: 12
  }
});
