param(
    [string]$BaseUrl = "http://localhost:8080/api",
    [string]$CourseId = "computer-networks",
    [string]$ChapterId = "ch1",
    [string]$ChapterTitle = "Chapter 1",
    [string]$StudentUsername = "e2e_student",
    [string]$StudentPassword = "Student123!",
    [string]$TeacherUsername = "e2e_teacher",
    [string]$TeacherPassword = "Teacher123!"
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Write-Step {
    param([string]$Message)
    Write-Host "\n==> $Message" -ForegroundColor Cyan
}

function Invoke-JsonApi {
    param(
        [Parameter(Mandatory = $true)][string]$Method,
        [Parameter(Mandatory = $true)][string]$Url,
        [hashtable]$Headers,
        $Body,
        [switch]$AllowError
    )

    try {
        if ($null -ne $Body) {
            $jsonBody = $Body | ConvertTo-Json -Depth 10
            return Invoke-RestMethod -Method $Method -Uri $Url -Headers $Headers -ContentType "application/json" -Body $jsonBody
        }
        return Invoke-RestMethod -Method $Method -Uri $Url -Headers $Headers
    }
    catch {
        if ($AllowError) {
            return $null
        }

        $statusCode = "N/A"
        $responseBody = ""
        if ($_.Exception.Response) {
            try { $statusCode = [int]$_.Exception.Response.StatusCode } catch {}
            try {
                $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
                $responseBody = $reader.ReadToEnd()
            } catch {}
        }

        throw "Request failed: $Method $Url`nStatus: $statusCode`nBody: $responseBody"
    }
}

function Ensure-LoginToken {
    param(
        [string]$Username,
        [string]$Password,
        [string]$Role
    )

    $loginUrl = "$BaseUrl/auth/login"
    $registerUrl = "$BaseUrl/auth/register"

    $loginResp = Invoke-JsonApi -Method "POST" -Url $loginUrl -Body @{
        username = $Username
        password = $Password
    } -AllowError

    if ($null -eq $loginResp -or $null -eq $loginResp.data -or [string]::IsNullOrWhiteSpace($loginResp.data.token)) {
        Write-Host "User $Username cannot login, trying auto-register..." -ForegroundColor Yellow
        $registerResp = Invoke-JsonApi -Method "POST" -Url $registerUrl -Body @{
            username = $Username
            email = "$Username@example.com"
            password = $Password
            role = $Role
            firstName = "E2E"
            lastName = $Role
        }

        if ($null -eq $registerResp -or $registerResp.code -ne 200) {
            throw "Auto-register failed: $Username"
        }

        $loginResp = Invoke-JsonApi -Method "POST" -Url $loginUrl -Body @{
            username = $Username
            password = $Password
        }
    }

    if ($null -eq $loginResp.data -or [string]::IsNullOrWhiteSpace($loginResp.data.token)) {
        throw "No token returned after login: $Username"
    }

    return $loginResp.data.token
}

function Get-ChapterOverviewItem {
    param(
        [string]$Token,
        [string]$TargetCourseId,
        [string]$TargetChapterId
    )

    $headers = @{ Authorization = "Bearer $Token" }
    $url = "$BaseUrl/api/data-analysis/chapter-quiz-overview?courseId=$TargetCourseId"
    $resp = Invoke-JsonApi -Method "GET" -Url $url -Headers $headers

    $items = @()
    if ($resp -and $resp.data) {
        $items = @($resp.data)
    }

    return $items | Where-Object { $_.chapterId -eq $TargetChapterId } | Select-Object -First 1
}

Write-Step "Prepare student and teacher accounts"
$studentToken = Ensure-LoginToken -Username $StudentUsername -Password $StudentPassword -Role "STUDENT"
$teacherToken = Ensure-LoginToken -Username $TeacherUsername -Password $TeacherPassword -Role "TEACHER"

Write-Step "Read teacher dashboard before submit"
$before = Get-ChapterOverviewItem -Token $teacherToken -TargetCourseId $CourseId -TargetChapterId $ChapterId
$beforeAttemptCount = if ($before) { [int]$before.attemptCount } else { 0 }
$beforeLatestSubmitAt = if ($before) { [string]$before.latestSubmitAt } else { "" }

Write-Step "Student loads chapter quiz questions"
$studentHeaders = @{ Authorization = "Bearer $studentToken" }
$getQuestionsUrl = "$BaseUrl/api/v1/chapter-quizzes/$CourseId/$ChapterId"
$questionsResp = Invoke-JsonApi -Method "GET" -Url $getQuestionsUrl -Headers $studentHeaders
$questions = @($questionsResp.data)

if ($questions.Count -eq 0) {
    throw "No questions returned, cannot continue. courseId=$CourseId, chapterId=$ChapterId"
}

Write-Host "Question count: $($questions.Count)" -ForegroundColor Green

Write-Step "Student submits answers"
$answerItems = @()
foreach ($q in $questions) {
    $answer = ""
    if ($q.PSObject.Properties.Name -contains "answer" -and -not [string]::IsNullOrWhiteSpace([string]$q.answer)) {
        $answer = [string]$q.answer
    }
    elseif ($q.PSObject.Properties.Name -contains "options" -and $q.options) {
        $optionKeys = @($q.options.PSObject.Properties.Name)
        if ($optionKeys.Count -gt 0) {
            $answer = [string]$optionKeys[0]
        }
    }

    $answerItems += @{
        questionId = [string]$q.id
        answer = $answer
    }
}

$submitUrl = "$BaseUrl/api/v1/chapter-quizzes/submit"
$submitResp = Invoke-JsonApi -Method "POST" -Url $submitUrl -Headers $studentHeaders -Body @{
    courseId = $CourseId
    chapterId = $ChapterId
    chapterTitle = $ChapterTitle
    answers = $answerItems
    timeSpent = 120
}

if ($null -eq $submitResp.data -or $null -eq $submitResp.data.attemptId) {
    throw "No attemptId returned after submit"
}

Write-Host "Submit ok: attemptId=$($submitResp.data.attemptId), score=$($submitResp.data.score)" -ForegroundColor Green

Write-Step "Poll teacher dashboard for new submission"
$maxRetries = 6
$retryIntervalSeconds = 2
$after = $null
$isVisible = $false

for ($i = 1; $i -le $maxRetries; $i++) {
    Start-Sleep -Seconds $retryIntervalSeconds
    $after = Get-ChapterOverviewItem -Token $teacherToken -TargetCourseId $CourseId -TargetChapterId $ChapterId

    if ($after) {
        $afterAttemptCount = [int]$after.attemptCount
        $afterLatestSubmitAt = [string]$after.latestSubmitAt
        if (($afterAttemptCount -gt $beforeAttemptCount) -or ($afterLatestSubmitAt -ne $beforeLatestSubmitAt)) {
            $isVisible = $true
            break
        }
    }

    Write-Host "Check #${i}: no change yet, retrying..." -ForegroundColor Yellow
}

if (-not $isVisible) {
    $afterAttemptCount = if ($after) { [int]$after.attemptCount } else { 0 }
    $afterLatestSubmitAt = if ($after) { [string]$after.latestSubmitAt } else { "" }

    throw "E2E failed: dashboard did not update in time. beforeAttempt=$beforeAttemptCount, afterAttempt=$afterAttemptCount, beforeLatest=$beforeLatestSubmitAt, afterLatest=$afterLatestSubmitAt"
}

$summary = [ordered]@{
    status = "PASS"
    courseId = $CourseId
    chapterId = $ChapterId
    beforeAttemptCount = $beforeAttemptCount
    afterAttemptCount = [int]$after.attemptCount
    beforeLatestSubmitAt = $beforeLatestSubmitAt
    afterLatestSubmitAt = [string]$after.latestSubmitAt
    attemptId = [string]$submitResp.data.attemptId
    submitScore = [int]$submitResp.data.score
    submitCorrectCount = [int]$submitResp.data.correctCount
    submitTotalQuestions = [int]$submitResp.data.totalQuestions
}

Write-Step "E2E passed"
$summary | ConvertTo-Json -Depth 5
