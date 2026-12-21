/**
 * GanitDost: Math Reasoning Test — Google Sheets Cloud Sync Backend
 *
 * HOW TO DEPLOY (2 Minutes):
 * 1. Create a new Google Sheet in Google Drive (e.g., "GanitDost_Backup").
 * 2. Click Extensions -> Apps Script.
 * 3. Delete any code in Code.gs and paste this entire file.
 * 4. Click Deploy -> New deployment -> Type: Web app.
 *    - Execute as: Me
 *    - Who has access: Anyone
 * 5. Copy the Web App URL (starts with https://script.google.com/macros/s/...)
 * 6. Paste it inside GanitDost App -> Settings -> Progress Cloud Auto-Sync -> Google Sheet Web App URL.
 */

function getOrCreateSheet(ss, name, headers) {
  var sheet = ss.getSheetByName(name);
  if (!sheet) {
    sheet = ss.insertSheet(name);
    sheet.appendRow(headers);
    sheet.getRange(1, 1, 1, headers.length).setFontWeight("bold");
  }
  return sheet;
}

function doPost(e) {
  try {
    var data = JSON.parse(e.postData.contents);
    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var user = data.user || {};
    var userPhone = String(user.phone || user.name || "default").trim();

    // 1. Test History Sheet
    var historySheet = getOrCreateSheet(ss, "TestHistory", [
      "UserKey", "SessionId", "Title", "Mode", "CategoryFilter",
      "TotalQuestions", "Correct", "Wrong", "Skipped", "Score", "Accuracy", "DurationSec", "CreatedAt"
    ]);
    var sessions = data.sessions || [];
    sessions.forEach(function(s) {
      historySheet.appendRow([
        userPhone, s.id, s.title, s.mode, s.categoryFilter,
        s.totalQuestions, s.correctCount, s.wrongCount, s.skippedCount,
        s.score, s.accuracy, s.durationSec, new Date(s.createdAt).toISOString()
      ]);
    });

    // 2. Attempted Questions & Answers Sheet
    var attemptsSheet = getOrCreateSheet(ss, "AttemptedQuestions", [
      "UserKey", "AttemptId", "SessionId", "QuestionId", "SelectedOption", "IsCorrect", "AttemptedAt"
    ]);
    var attempts = data.attempts || [];
    attempts.forEach(function(a) {
      attemptsSheet.appendRow([
        userPhone, a.id, a.sessionId, a.questionId, a.selectedOption, a.isCorrect,
        new Date(a.attemptedAt).toISOString()
      ]);
    });

    // 3. Mistake Vault Sheet (update existing row for userPhone + questionId if present)
    var vaultSheet = getOrCreateSheet(ss, "MistakeVault", [
      "UserKey", "QuestionId", "WrongCount", "LastWrongAt", "Resolved", "Note"
    ]);
    var mistakes = data.mistakes || [];
    if (mistakes.length > 0) {
      var existingVaultRows = vaultSheet.getLastRow() > 1
        ? vaultSheet.getRange(2, 1, vaultSheet.getLastRow() - 1, 2).getValues()
        : [];
      var rowIndexMap = {};
      for (var i = 0; i < existingVaultRows.length; i++) {
        var key = String(existingVaultRows[i][0]).trim() + "_" + String(existingVaultRows[i][1]).trim();
        rowIndexMap[key] = i + 2;
      }
      mistakes.forEach(function(m) {
        var mKey = userPhone + "_" + String(m.questionId);
        var rowValues = [
          userPhone, m.questionId, m.wrongCount,
          new Date(m.lastWrongAt).toISOString(), m.resolved, m.note || ""
        ];
        if (rowIndexMap[mKey]) {
          vaultSheet.getRange(rowIndexMap[mKey], 1, 1, 6).setValues([rowValues]);
        } else {
          vaultSheet.appendRow(rowValues);
          rowIndexMap[mKey] = vaultSheet.getLastRow();
        }
      });
    }

    return ContentService
      .createTextOutput(JSON.stringify({ status: "ok", syncedSessions: sessions.length, syncedAttempts: attempts.length, syncedMistakes: mistakes.length }))
      .setMimeType(ContentService.MimeType.JSON);

  } catch (err) {
    return ContentService
      .createTextOutput(JSON.stringify({ status: "error", message: err.toString() }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}

function doGet(e) {
  try {
    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var action = (e.parameter && e.parameter.action) || "restore";
    if (action === "ping") {
      return ContentService
        .createTextOutput(JSON.stringify({ status: "ok", action: "ping", sheetName: ss.getName() }))
        .setMimeType(ContentService.MimeType.JSON);
    }

    var phone = ((e.parameter && e.parameter.phone) || "").trim();
    if (!phone) {
      return ContentService
        .createTextOutput(JSON.stringify({ status: "error", message: "Missing phone/backup key." }))
        .setMimeType(ContentService.MimeType.JSON);
    }

    var sessions = [];
    var historySheet = ss.getSheetByName("TestHistory");
    if (historySheet && historySheet.getLastRow() > 1) {
      var rows = historySheet.getRange(2, 1, historySheet.getLastRow() - 1, 13).getValues();
      rows.forEach(function(r) {
        if (String(r[0]).trim() === String(phone)) {
          sessions.push({
            id: Number(r[1]) || 0,
            title: String(r[2]),
            mode: String(r[3]),
            categoryFilter: String(r[4]),
            totalQuestions: Number(r[5]) || 0,
            correctCount: Number(r[6]) || 0,
            wrongCount: Number(r[7]) || 0,
            skippedCount: Number(r[8]) || 0,
            score: Number(r[9]) || 0,
            accuracy: Number(r[10]) || 0,
            durationSec: Number(r[11]) || 0,
            createdAt: new Date(r[12]).getTime() || Date.now(),
            synced: 1
          });
        }
      });
    }

    var mistakeMap = {};
    var vaultSheet = ss.getSheetByName("MistakeVault");
    if (vaultSheet && vaultSheet.getLastRow() > 1) {
      var mRows = vaultSheet.getRange(2, 1, vaultSheet.getLastRow() - 1, 6).getValues();
      mRows.forEach(function(r) {
        if (String(r[0]).trim() === String(phone)) {
          var qId = Number(r[1]) || 0;
          mistakeMap[qId] = {
            questionId: qId,
            wrongCount: Number(r[2]) || 1,
            lastWrongAt: new Date(r[3]).getTime() || Date.now(),
            resolved: Number(r[4]) || 0,
            note: String(r[5] || ""),
            synced: 1
          };
        }
      });
    }
    var mistakes = Object.keys(mistakeMap).map(function(k) { return mistakeMap[k]; });

    return ContentService
      .createTextOutput(JSON.stringify({ status: "ok", action: action, sessions: sessions, mistakes: mistakes }))
      .setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService
      .createTextOutput(JSON.stringify({ status: "error", message: err.toString() }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}
