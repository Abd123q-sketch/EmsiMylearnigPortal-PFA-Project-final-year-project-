# Script PowerShell pour appliquer la correction de la base de données
# Utilise Java et JDBC pour se connecter à MySQL

Write-Host "🔧 Application de la correction video_session..." -ForegroundColor Green

# Compiler le projet d'abord
Write-Host "📦 Compilation du projet..." -ForegroundColor Yellow
.\mvnw.cmd clean compile

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Erreur de compilation" -ForegroundColor Red
    exit 1
}

Write-Host "✅ Compilation réussie" -ForegroundColor Green

# Créer un script Java temporaire pour appliquer la correction
$javaScript = @"
import java.sql.*;

public class DatabaseFix {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/emsimylearning?useSSL=false&serverTimezone=UTC";
        String username = "root";
        String password = "Abdou20032025";
        
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            System.out.println("🔗 Connexion à la base de données réussie");
            
            // Supprimer la colonne is_open si elle existe
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE video_session DROP COLUMN IF EXISTS is_open");
                System.out.println("✅ Colonne is_open supprimée (si elle existait)");
            }
            
            // S'assurer que is_active existe
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE video_session ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE");
                System.out.println("✅ Colonne is_active vérifiée/créée");
            }
            
            // Vérifier la structure
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("DESCRIBE video_session")) {
                System.out.println("\n📋 Structure de la table video_session :");
                System.out.println("Field\t\tType\t\tNull\tKey\tDefault\tExtra");
                System.out.println("-----\t\t----\t\t----\t---\t-------\t-----");
                while (rs.next()) {
                    String field = rs.getString("Field");
                    String type = rs.getString("Type");
                    String null_ = rs.getString("Null");
                    String key = rs.getString("Key");
                    String default_ = rs.getString("Default");
                    String extra = rs.getString("Extra");
                    System.out.println(field + "\t\t" + type + "\t\t" + null_ + "\t" + key + "\t" + default_ + "\t" + extra);
                }
            }
            
            System.out.println("\n🎉 Correction appliquée avec succès !");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
"@

# Sauvegarder le script Java
$javaScript | Out-File -FilePath "DatabaseFix.java" -Encoding UTF8

Write-Host "📝 Script Java créé" -ForegroundColor Yellow

# Compiler et exécuter le script Java
Write-Host "🚀 Exécution de la correction..." -ForegroundColor Yellow

# Ajouter le driver MySQL au classpath
$mysqlJar = "target/dependency/mysql-connector-java.jar"
if (-not (Test-Path $mysqlJar)) {
    Write-Host "📥 Téléchargement des dépendances..." -ForegroundColor Yellow
    .\mvnw.cmd dependency:copy-dependencies
}

# Compiler le script Java
javac -cp "target/dependency/*" DatabaseFix.java

if ($LASTEXITCODE -eq 0) {
    # Exécuter le script
    java -cp ".;target/dependency/*" DatabaseFix
} else {
    Write-Host "❌ Erreur de compilation du script Java" -ForegroundColor Red
}

# Nettoyer les fichiers temporaires
Remove-Item "DatabaseFix.java" -ErrorAction SilentlyContinue
Remove-Item "DatabaseFix.class" -ErrorAction SilentlyContinue

Write-Host "`n🎯 Correction terminée !" -ForegroundColor Green
Write-Host "Vous pouvez maintenant redémarrer l'application Spring Boot" -ForegroundColor Cyan 