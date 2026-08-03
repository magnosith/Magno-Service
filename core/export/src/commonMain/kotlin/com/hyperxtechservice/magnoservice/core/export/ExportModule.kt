package com.hyperxtechservice.magnoservice.core.export

import org.koin.core.module.Module

/** Fornece o ShareController específico da plataforma. */
expect fun platformExportModule(): Module
