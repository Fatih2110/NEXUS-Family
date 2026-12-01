package com.example.data.local

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    suspend fun exportJsonBackup(context: Context, db: HomeNexusDatabase, uri: Uri): Boolean {
        return try {
            val json = buildBackupJson(db)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toString(2).toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun exportRawDatabase(context: Context, uri: Uri): Boolean {
        return try {
            val dbFile = context.getDatabasePath(HomeNexusDatabase.DB_NAME)
            if (!dbFile.exists()) return false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                dbFile.inputStream().use { input -> input.copyTo(out) }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun restoreFromJsonUri(context: Context, db: HomeNexusDatabase, uri: Uri): Boolean {
        return try {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return false
            val root = JSONObject(raw)
            if (root.optString("app") != "HOME_NEXUS") return false

            db.withTransaction {
                val core = db.coreDao()
                val house = db.houseDao()
                val child = db.childDao()
                val finance = db.financeDao()
                val life = db.lifeDao()

                core.clearMembers()
                house.clearTasks(); house.clearTaskHistory(); house.clearInventory(); house.clearShopping()
                child.clearChildren(); child.clearGrowth(); child.clearMilestones(); child.clearActivities(); child.clearHealth()
                finance.clearTransactions(); finance.clearBudgets(); finance.clearSavingsGoals(); finance.clearSavingsDeposits()
                finance.clearInstallments(); finance.clearInstallmentPayments()
                life.clearCalendarEvents(); life.clearReminders(); life.clearNotes(); life.clearTimeline()
                life.clearHabits(); life.clearHabitLogs(); life.clearFamilyGoals(); life.clearAchievements()
                life.clearDailyChecklist(); life.clearMonthlyReviews()

                root.optJSONObject("profile")?.let { p ->
                    core.upsertProfile(
                        FamilyProfileEntity(
                            id = 1,
                            familyName = p.optString("familyName"),
                            city = p.optString("city", "Jakarta"),
                            currencyCode = p.optString("currencyCode", "IDR"),
                            darkMode = p.optBoolean("darkMode", false),
                            pinHash = p.optString("pinHash", ""),
                            lockFinancePage = p.optBoolean("lockFinancePage", false),
                            notificationsEnabled = p.optBoolean("notificationsEnabled", true),
                            onboardingCompleted = p.optBoolean("onboardingCompleted", true),
                            updatedAt = p.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }

                root.optJSONArray("members")?.forEachObj { o ->
                    core.upsertMember(
                        FamilyMemberEntity(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            role = o.optString("role"),
                            birthDateMillis = if (o.isNull("birthDateMillis")) null else o.optLong("birthDateMillis"),
                            photoUri = o.optString("photoUri").takeIf { it.isNotBlank() && it != "null" },
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("houseTasks")?.forEachObj { o ->
                    house.upsertTask(
                        HouseTaskEntity(
                            id = o.optLong("id"),
                            title = o.optString("title"),
                            category = o.optString("category"),
                            frequency = o.optString("frequency"),
                            assignee = o.optString("assignee"),
                            scheduledTime = o.optString("scheduledTime", "08:00"),
                            isCompleted = o.optBoolean("isCompleted"),
                            lastCompletedAt = if (o.isNull("lastCompletedAt")) null else o.optLong("lastCompletedAt"),
                            createdAt = o.optLong("createdAt")
                        )
                    )
                }

                root.optJSONArray("taskHistory")?.forEachObj { o ->
                    house.insertTaskHistory(
                        TaskHistoryEntity(
                            id = o.optLong("id"),
                            taskId = o.optLong("taskId"),
                            taskTitle = o.optString("taskTitle"),
                            category = o.optString("category"),
                            completedBy = o.optString("completedBy"),
                            completedAt = o.optLong("completedAt"),
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("inventory")?.forEachObj { o ->
                    house.upsertInventoryItem(
                        InventoryItemEntity(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            category = o.optString("category"),
                            quantity = o.optDouble("quantity"),
                            unit = o.optString("unit"),
                            minStock = o.optDouble("minStock"),
                            unitPriceIdr = o.optLong("unitPriceIdr"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }

                root.optJSONArray("shopping")?.forEachObj { o ->
                    house.upsertShoppingItem(
                        ShoppingItemEntity(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            category = o.optString("category"),
                            quantity = o.optDouble("quantity"),
                            unit = o.optString("unit"),
                            estimatedPriceIdr = o.optLong("estimatedPriceIdr"),
                            priorityType = o.optString("priorityType", "POKOK"),
                            isPurchased = o.optBoolean("isPurchased"),
                            purchasedAt = if (o.isNull("purchasedAt")) null else o.optLong("purchasedAt"),
                            createdAt = o.optLong("createdAt")
                        )
                    )
                }

                root.optJSONArray("children")?.forEachObj { o ->
                    child.upsertChild(
                        ChildProfileEntity(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            photoUri = o.optString("photoUri").takeIf { it.isNotBlank() && it != "null" },
                            birthDateMillis = o.optLong("birthDateMillis"),
                            gender = o.optString("gender", "L"),
                            importantNotes = o.optString("importantNotes")
                        )
                    )
                }

                root.optJSONArray("childGrowth")?.forEachObj { o ->
                    child.upsertGrowth(
                        ChildGrowthEntity(
                            id = o.optLong("id"),
                            childId = o.optLong("childId"),
                            measuredAtMillis = o.optLong("measuredAtMillis"),
                            weightKg = o.optDouble("weightKg"),
                            heightCm = o.optDouble("heightCm"),
                            headCircumferenceCm = o.optDouble("headCircumferenceCm"),
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("childMilestones")?.forEachObj { o ->
                    child.upsertMilestone(
                        ChildMilestoneEntity(
                            id = o.optLong("id"),
                            childId = o.optLong("childId"),
                            domain = o.optString("domain"),
                            ageBandMonths = o.optString("ageBandMonths"),
                            title = o.optString("title"),
                            isAchieved = o.optBoolean("isAchieved"),
                            achievedAtMillis = if (o.isNull("achievedAtMillis")) null else o.optLong("achievedAtMillis"),
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("childActivities")?.forEachObj { o ->
                    child.upsertActivity(
                        ChildActivityLogEntity(
                            id = o.optLong("id"),
                            childId = o.optLong("childId"),
                            activityType = o.optString("activityType"),
                            title = o.optString("title"),
                            detail = o.optString("detail"),
                            photoUri = o.optString("photoUri").takeIf { it.isNotBlank() && it != "null" },
                            timestamp = o.optLong("timestamp")
                        )
                    )
                }

                root.optJSONArray("childHealth")?.forEachObj { o ->
                    child.upsertHealth(
                        ChildHealthEntity(
                            id = o.optLong("id"),
                            childId = o.optLong("childId"),
                            recordType = o.optString("recordType"),
                            title = o.optString("title"),
                            scheduledDateMillis = o.optLong("scheduledDateMillis"),
                            isCompleted = o.optBoolean("isCompleted"),
                            completedDateMillis = if (o.isNull("completedDateMillis")) null else o.optLong("completedDateMillis"),
                            providerOrDose = o.optString("providerOrDose"),
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("transactions")?.forEachObj { o ->
                    finance.upsertTransaction(
                        FinanceTransactionEntity(
                            id = o.optLong("id"),
                            type = o.optString("type"),
                            category = o.optString("category"),
                            amountIdr = o.optLong("amountIdr"),
                            dateMillis = o.optLong("dateMillis"),
                            paymentMethod = o.optString("paymentMethod"),
                            description = o.optString("description"),
                            createdAt = o.optLong("createdAt")
                        )
                    )
                }

                root.optJSONArray("budgets")?.forEachObj { o ->
                    finance.upsertBudget(
                        MonthlyBudgetEntity(
                            id = o.optLong("id"),
                            category = o.optString("category"),
                            monthKey = o.optString("monthKey"),
                            limitAmountIdr = o.optLong("limitAmountIdr")
                        )
                    )
                }

                root.optJSONArray("savingsGoals")?.forEachObj { o ->
                    finance.upsertSavingsGoal(
                        SavingsGoalEntity(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            category = o.optString("category"),
                            targetAmountIdr = o.optLong("targetAmountIdr"),
                            currentAmountIdr = o.optLong("currentAmountIdr"),
                            targetDateMillis = if (o.isNull("targetDateMillis")) null else o.optLong("targetDateMillis"),
                            createdAt = o.optLong("createdAt")
                        )
                    )
                }

                root.optJSONArray("savingsDeposits")?.forEachObj { o ->
                    finance.insertSavingsDeposit(
                        SavingsDepositEntity(
                            id = o.optLong("id"),
                            goalId = o.optLong("goalId"),
                            amountIdr = o.optLong("amountIdr"),
                            dateMillis = o.optLong("dateMillis"),
                            note = o.optString("note")
                        )
                    )
                }

                root.optJSONArray("installments")?.forEachObj { o ->
                    finance.upsertInstallment(
                        InstallmentEntity(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            totalLiabilityIdr = o.optLong("totalLiabilityIdr"),
                            monthlyAmountIdr = o.optLong("monthlyAmountIdr"),
                            dueDayOfMonth = o.optInt("dueDayOfMonth"),
                            remainingLiabilityIdr = o.optLong("remainingLiabilityIdr"),
                            totalMonths = o.optInt("totalMonths"),
                            paidMonths = o.optInt("paidMonths"),
                            lastPaidMonthKey = o.optString("lastPaidMonthKey"),
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("installmentPayments")?.forEachObj { o ->
                    finance.insertInstallmentPayment(
                        InstallmentPaymentEntity(
                            id = o.optLong("id"),
                            installmentId = o.optLong("installmentId"),
                            amountIdr = o.optLong("amountIdr"),
                            paidAtMillis = o.optLong("paidAtMillis"),
                            note = o.optString("note")
                        )
                    )
                }

                root.optJSONArray("calendarEvents")?.forEachObj { o ->
                    life.upsertCalendarEvent(
                        CalendarEventEntity(
                            id = o.optLong("id"),
                            title = o.optString("title"),
                            category = o.optString("category"),
                            dateMillis = o.optLong("dateMillis"),
                            timeLabel = o.optString("timeLabel"),
                            location = o.optString("location"),
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("reminders")?.forEachObj { o ->
                    life.upsertReminder(
                        SmartReminderEntity(
                            id = o.optLong("id"),
                            title = o.optString("title"),
                            category = o.optString("category"),
                            triggerAtMillis = o.optLong("triggerAtMillis"),
                            repeatRule = o.optString("repeatRule"),
                            isEnabled = o.optBoolean("isEnabled"),
                            isCompleted = o.optBoolean("isCompleted"),
                            notes = o.optString("notes")
                        )
                    )
                }

                root.optJSONArray("notes")?.forEachObj { o ->
                    life.upsertNote(
                        FamilyNoteEntity(
                            id = o.optLong("id"),
                            title = o.optString("title"),
                            content = o.optString("content"),
                            category = o.optString("category"),
                            photoUri = o.optString("photoUri").takeIf { it.isNotBlank() && it != "null" },
                            isPinned = o.optBoolean("isPinned"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }

                root.optJSONArray("timeline")?.forEachObj { o ->
                    life.upsertTimelineEvent(
                        TimelineEventEntity(
                            id = o.optLong("id"),
                            title = o.optString("title"),
                            category = o.optString("category"),
                            eventDateMillis = o.optLong("eventDateMillis"),
                            description = o.optString("description"),
                            memberName = o.optString("memberName"),
                            photoUri = o.optString("photoUri").takeIf { it.isNotBlank() && it != "null" }
                        )
                    )
                }

                root.optJSONArray("habits")?.forEachObj { o ->
                    life.upsertHabit(
                        HabitEntity(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            category = o.optString("category"),
                            targetPerWeek = o.optInt("targetPerWeek"),
                            currentStreak = o.optInt("currentStreak"),
                            bestStreak = o.optInt("bestStreak")
                        )
                    )
                }

                root.optJSONArray("habitLogs")?.forEachObj { o ->
                    life.upsertHabitLog(
                        HabitLogEntity(
                            id = o.optLong("id"),
                            habitId = o.optLong("habitId"),
                            dateKey = o.optString("dateKey"),
                            completed = o.optBoolean("completed")
                        )
                    )
                }

                root.optJSONArray("familyGoals")?.forEachObj { o ->
                    life.upsertFamilyGoal(
                        FamilyGoalEntity(
                            id = o.optLong("id"),
                            title = o.optString("title"),
                            category = o.optString("category"),
                            progressPercent = o.optInt("progressPercent"),
                            isCompleted = o.optBoolean("isCompleted"),
                            createdAt = o.optLong("createdAt")
                        )
                    )
                }

                root.optJSONArray("achievements")?.forEachObj { o ->
                    life.insertAchievement(
                        AchievementEntity(
                            code = o.optString("code"),
                            title = o.optString("title"),
                            description = o.optString("description"),
                            unlockedAtMillis = o.optLong("unlockedAtMillis")
                        )
                    )
                }

                root.optJSONArray("dailyChecklist")?.forEachObj { o ->
                    life.upsertDailyChecklist(
                        DailyChecklistEntity(
                            id = o.optLong("id"),
                            title = o.optString("title"),
                            dateKey = o.optString("dateKey"),
                            isChecked = o.optBoolean("isChecked")
                        )
                    )
                }

                root.optJSONArray("monthlyReviews")?.forEachObj { o ->
                    life.upsertMonthlyReview(
                        MonthlyReviewEntity(
                            monthKey = o.optString("monthKey"),
                            highlights = o.optString("highlights"),
                            lessonsLearned = o.optString("lessonsLearned"),
                            nextMonthFocus = o.optString("nextMonthFocus"),
                            rating = o.optInt("rating", 5),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun buildBackupJson(db: HomeNexusDatabase): JSONObject {
        val core = db.coreDao()
        val house = db.houseDao()
        val child = db.childDao()
        val finance = db.financeDao()
        val life = db.lifeDao()

        val root = JSONObject()
        root.put("app", "HOME_NEXUS")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        core.getProfileOnce()?.let { p ->
            root.put("profile", JSONObject().apply {
                put("familyName", p.familyName)
                put("city", p.city)
                put("currencyCode", p.currencyCode)
                put("darkMode", p.darkMode)
                put("pinHash", p.pinHash)
                put("lockFinancePage", p.lockFinancePage)
                put("notificationsEnabled", p.notificationsEnabled)
                put("onboardingCompleted", p.onboardingCompleted)
                put("updatedAt", p.updatedAt)
            })
        }

        root.put("members", JSONArray().apply {
            core.getMembersOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("role", it.role)
                    put("birthDateMillis", it.birthDateMillis ?: JSONObject.NULL)
                    put("photoUri", it.photoUri ?: JSONObject.NULL); put("notes", it.notes)
                })
            }
        })

        root.put("houseTasks", JSONArray().apply {
            house.getTasksOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("category", it.category)
                    put("frequency", it.frequency); put("assignee", it.assignee)
                    put("scheduledTime", it.scheduledTime); put("isCompleted", it.isCompleted)
                    put("lastCompletedAt", it.lastCompletedAt ?: JSONObject.NULL); put("createdAt", it.createdAt)
                })
            }
        })

        root.put("taskHistory", JSONArray().apply {
            house.getTaskHistoryOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("taskId", it.taskId); put("taskTitle", it.taskTitle)
                    put("category", it.category); put("completedBy", it.completedBy)
                    put("completedAt", it.completedAt); put("notes", it.notes)
                })
            }
        })

        root.put("inventory", JSONArray().apply {
            house.getInventoryOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("category", it.category)
                    put("quantity", it.quantity); put("unit", it.unit); put("minStock", it.minStock)
                    put("unitPriceIdr", it.unitPriceIdr); put("updatedAt", it.updatedAt)
                })
            }
        })

        root.put("shopping", JSONArray().apply {
            house.getShoppingOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("category", it.category)
                    put("quantity", it.quantity); put("unit", it.unit)
                    put("estimatedPriceIdr", it.estimatedPriceIdr); put("priorityType", it.priorityType)
                    put("isPurchased", it.isPurchased)
                    put("purchasedAt", it.purchasedAt ?: JSONObject.NULL); put("createdAt", it.createdAt)
                })
            }
        })

        root.put("children", JSONArray().apply {
            child.getChildrenOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("photoUri", it.photoUri ?: JSONObject.NULL)
                    put("birthDateMillis", it.birthDateMillis); put("gender", it.gender); put("importantNotes", it.importantNotes)
                })
            }
        })

        root.put("childGrowth", JSONArray().apply {
            child.getGrowthOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("childId", it.childId); put("measuredAtMillis", it.measuredAtMillis)
                    put("weightKg", it.weightKg); put("heightCm", it.heightCm)
                    put("headCircumferenceCm", it.headCircumferenceCm); put("notes", it.notes)
                })
            }
        })

        root.put("childMilestones", JSONArray().apply {
            child.getMilestonesOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("childId", it.childId); put("domain", it.domain)
                    put("ageBandMonths", it.ageBandMonths); put("title", it.title); put("isAchieved", it.isAchieved)
                    put("achievedAtMillis", it.achievedAtMillis ?: JSONObject.NULL); put("notes", it.notes)
                })
            }
        })

        root.put("childActivities", JSONArray().apply {
            child.getActivitiesOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("childId", it.childId); put("activityType", it.activityType)
                    put("title", it.title); put("detail", it.detail)
                    put("photoUri", it.photoUri ?: JSONObject.NULL); put("timestamp", it.timestamp)
                })
            }
        })

        root.put("childHealth", JSONArray().apply {
            child.getHealthOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("childId", it.childId); put("recordType", it.recordType)
                    put("title", it.title); put("scheduledDateMillis", it.scheduledDateMillis)
                    put("isCompleted", it.isCompleted); put("completedDateMillis", it.completedDateMillis ?: JSONObject.NULL)
                    put("providerOrDose", it.providerOrDose); put("notes", it.notes)
                })
            }
        })

        root.put("transactions", JSONArray().apply {
            finance.getTransactionsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("type", it.type); put("category", it.category)
                    put("amountIdr", it.amountIdr); put("dateMillis", it.dateMillis)
                    put("paymentMethod", it.paymentMethod); put("description", it.description); put("createdAt", it.createdAt)
                })
            }
        })

        root.put("budgets", JSONArray().apply {
            finance.getBudgetsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("category", it.category); put("monthKey", it.monthKey)
                    put("limitAmountIdr", it.limitAmountIdr)
                })
            }
        })

        root.put("savingsGoals", JSONArray().apply {
            finance.getSavingsGoalsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("category", it.category)
                    put("targetAmountIdr", it.targetAmountIdr); put("currentAmountIdr", it.currentAmountIdr)
                    put("targetDateMillis", it.targetDateMillis ?: JSONObject.NULL); put("createdAt", it.createdAt)
                })
            }
        })

        root.put("savingsDeposits", JSONArray().apply {
            finance.getSavingsDepositsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("goalId", it.goalId); put("amountIdr", it.amountIdr)
                    put("dateMillis", it.dateMillis); put("note", it.note)
                })
            }
        })

        root.put("installments", JSONArray().apply {
            finance.getInstallmentsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("totalLiabilityIdr", it.totalLiabilityIdr)
                    put("monthlyAmountIdr", it.monthlyAmountIdr); put("dueDayOfMonth", it.dueDayOfMonth)
                    put("remainingLiabilityIdr", it.remainingLiabilityIdr); put("totalMonths", it.totalMonths)
                    put("paidMonths", it.paidMonths); put("lastPaidMonthKey", it.lastPaidMonthKey); put("notes", it.notes)
                })
            }
        })

        root.put("installmentPayments", JSONArray().apply {
            finance.getInstallmentPaymentsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("installmentId", it.installmentId); put("amountIdr", it.amountIdr)
                    put("paidAtMillis", it.paidAtMillis); put("note", it.note)
                })
            }
        })

        root.put("calendarEvents", JSONArray().apply {
            life.getCalendarEventsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("category", it.category)
                    put("dateMillis", it.dateMillis); put("timeLabel", it.timeLabel)
                    put("location", it.location); put("notes", it.notes)
                })
            }
        })

        root.put("reminders", JSONArray().apply {
            life.getRemindersOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("category", it.category)
                    put("triggerAtMillis", it.triggerAtMillis); put("repeatRule", it.repeatRule)
                    put("isEnabled", it.isEnabled); put("isCompleted", it.isCompleted); put("notes", it.notes)
                })
            }
        })

        root.put("notes", JSONArray().apply {
            life.getNotesOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("content", it.content)
                    put("category", it.category); put("photoUri", it.photoUri ?: JSONObject.NULL)
                    put("isPinned", it.isPinned); put("updatedAt", it.updatedAt)
                })
            }
        })

        root.put("timeline", JSONArray().apply {
            life.getTimelineOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("category", it.category)
                    put("eventDateMillis", it.eventDateMillis); put("description", it.description)
                    put("memberName", it.memberName); put("photoUri", it.photoUri ?: JSONObject.NULL)
                })
            }
        })

        root.put("habits", JSONArray().apply {
            life.getHabitsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("category", it.category)
                    put("targetPerWeek", it.targetPerWeek); put("currentStreak", it.currentStreak)
                    put("bestStreak", it.bestStreak)
                })
            }
        })

        root.put("habitLogs", JSONArray().apply {
            life.getHabitLogsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("habitId", it.habitId); put("dateKey", it.dateKey)
                    put("completed", it.completed)
                })
            }
        })

        root.put("familyGoals", JSONArray().apply {
            life.getFamilyGoalsOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("category", it.category)
                    put("progressPercent", it.progressPercent); put("isCompleted", it.isCompleted)
                    put("createdAt", it.createdAt)
                })
            }
        })

        root.put("achievements", JSONArray().apply {
            life.getAchievementsOnce().forEach {
                put(JSONObject().apply {
                    put("code", it.code); put("title", it.title); put("description", it.description)
                    put("unlockedAtMillis", it.unlockedAtMillis)
                })
            }
        })

        root.put("dailyChecklist", JSONArray().apply {
            life.getDailyChecklistOnce().forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("dateKey", it.dateKey)
                    put("isChecked", it.isChecked)
                })
            }
        })

        root.put("monthlyReviews", JSONArray().apply {
            life.getMonthlyReviewsOnce().forEach {
                put(JSONObject().apply {
                    put("monthKey", it.monthKey); put("highlights", it.highlights)
                    put("lessonsLearned", it.lessonsLearned); put("nextMonthFocus", it.nextMonthFocus)
                    put("rating", it.rating); put("updatedAt", it.updatedAt)
                })
            }
        })

        return root
    }

    private inline fun JSONArray.forEachObj(block: (JSONObject) -> Unit) {
        for (i in 0 until length()) {
            block(getJSONObject(i))
        }
    }
}
