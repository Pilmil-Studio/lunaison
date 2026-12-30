package fr.lunaison.ui.backup

import fr.pilmil.core.platform.backup.BackupVault
import fr.pilmil.core.platform.backup.IosBackupVault

internal actual fun platformBackupVault(iterations: Int): BackupVault =
    IosBackupVault(iterations = iterations)
