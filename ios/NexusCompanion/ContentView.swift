import SwiftUI

struct ContentView: View {
    var body: some View {
        ZStack {
            LinearGradient(
                colors: [Color(red: 0.06, green: 0.10, blue: 0.21), .black, Color(red: 0.15, green: 0.07, blue: 0.23)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            .ignoresSafeArea()

            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    Text("NEXUS")
                        .font(.system(size: 34, weight: .bold, design: .rounded))
                        .tracking(5)
                    Text("MINECRAFT JAVA COMPANION")
                        .font(.caption2.weight(.semibold))
                        .tracking(2)
                        .foregroundStyle(.white.opacity(0.6))

                    glassCard {
                        Text("ТВОЯ ИГРОВАЯ СТАНЦИЯ").font(.caption).foregroundStyle(.white.opacity(0.6))
                        Text("iPhone / iPad").font(.title2.bold())
                        Text("Диагностика устройства будет добавлена отдельно.")
                            .foregroundStyle(.white.opacity(0.7))
                    }

                    glassCard {
                        Text("FPS: НЕ ИЗМЕРЕН").font(.title2.bold())
                        Text("iOS-компаньон не запускает Minecraft Java. Здесь будут профили, сборки и результаты тестов с Android-устройства.")
                            .foregroundStyle(.white.opacity(0.7))
                    }
                }
                .foregroundStyle(.white)
                .padding(22)
            }
        }
    }

    private func glassCard<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 10, content: content)
            .padding(18)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 24))
            .overlay {
                RoundedRectangle(cornerRadius: 24)
                    .stroke(.white.opacity(0.14), lineWidth: 1)
            }
    }
}
