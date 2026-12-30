package fr.lunaison.ui.backup

import fr.pilmil.core.platform.backup.AndroidBackupVault
import fr.pilmil.core.platform.backup.BackupVault

internal actual fun platformBackupVault(iterations: Int): BackupVault =
    AndroidBackupVault(iterations = iterations)
