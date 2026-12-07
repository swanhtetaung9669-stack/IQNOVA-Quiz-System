package quiz;

public final class LanguageSupport {

    private LanguageSupport() {
    }

    public static String injectInto(String html) {
        int bodyEnd = html.lastIndexOf("</body>");
        if (bodyEnd < 0) {
            throw new IllegalArgumentException(
                    "Cannot add language support to HTML without a body element.");
        }

        return html.substring(0, bodyEnd)
                + getScript()
                + html.substring(bodyEnd);
    }

    private static String getScript() {
        return """
<script>
(function() {
    const languageKey = "onlineQuizLanguage";
    const translations = {
        "Test your knowledge! Challenge yourself! Have fun!": "သင့်အသိပညာကို စမ်းသပ်ပြီး စိန်ခေါ်မှုကို ပျော်ရွှင်စွာ ရင်ဆိုင်လိုက်ပါ။",
        "Ready for the Challenge?": "စိန်ခေါ်မှုအတွက် အသင့်ဖြစ်ပြီလား။",
        "Explore different categories, answer exciting questions, and see how well you perform!": "အမျိုးအစားအမျိုးမျိုးကို ရွေးချယ်၊ စိတ်ဝင်စားဖွယ်မေးခွန်းများကို ဖြေဆိုပြီး သင့်ရလဒ်ကို ကြည့်ရှုပါ။",
        "Single Player": "တစ်ဦးတည်းကစားရန်",
        "Multiplayer": "အများနှင့်ကစားရန်",
        "View Leaderboard": "အမှတ်စာရင်းကြည့်ရန်",
        "Test Knowledge": "အသိပညာစမ်းသပ်ရန်",
        "Beat the Timer": "အချိန်မကုန်မီ ဖြေဆိုရန်",
        "Earn Your Rank": "အဆင့်ရယူရန်",
        "IQNOVA · Think Beyond. Play Smarter.": "IQNOVA · အတွေးကို ကျော်လွန်ပါ။ ပိုမိုထက်မြက်စွာ ကစားပါ။",
        "Choose Your Challenge!": "သင့်စိန်ခေါ်မှုကို ရွေးချယ်ပါ။",
        "Choose Your": "သင့်",
        "Challenge!": "စိန်ခေါ်မှုကို ရွေးချယ်ပါ!",
        "Ready to Play?": "ကစားရန် အသင့်ဖြစ်ပြီလား။",
        "Set up your player profile and choose your challenge.": "ကစားသူအချက်အလက်ကို ဖြည့်ပြီး စိန်ခေါ်မှုကို ရွေးချယ်ပါ။",
        "Please wait...": "ခဏစောင့်ပါ...",
        "Start Quiz →": "ဉာဏ်စမ်းစတင်ရန် →",
        "Connecting to group...": "အဖွဲ့သို့ ချိတ်ဆက်နေသည်...",
        "Loading leaderboard...": "အမှတ်စာရင်းကို ဖွင့်နေသည်...",
        "CATEGORY": "အမျိုးအစား",
        "Multiplayer Results": "အများကစားရလဒ်များ",
        "Your performance summary": "သင့်ရလဒ်အကျဉ်းချုပ်",
        "FILTER CATEGORY": "အမျိုးအစားစစ်ထုတ်ရန်",
        "No players found in this category.": "ဤအမျိုးအစားတွင် ကစားသူမတွေ့ပါ။",
        "IQNOVA | Multiplayer Mode": "IQNOVA | အများနှင့်ကစားသည့်စနစ်",
        "Enter your name and prepare to beat the clock!": "သင့်အမည်ကို ရိုက်ထည့်ပြီး အချိန်မကုန်မီ ဖြေဆိုရန် အသင့်ပြင်ပါ။",
        "PLAYER NAME": "ကစားသူအမည်",
        "SELECT CATEGORY": "အမျိုးအစားရွေးပါ",
        "Select Category": "အမျိုးအစားရွေးပါ",
        "Enter your name": "သင့်အမည်ကို ရိုက်ထည့်ပါ",
        "Loading categories...": "အမျိုးအစားများကို ဖွင့်နေသည်...",
        "Start Quiz": "ဉာဏ်စမ်းစတင်ရန်",
        "Finish": "ပြီးဆုံးရန်",
        "Starting...": "စတင်နေသည်...",
        "Back to Home": "ပင်မစာမျက်နှာသို့",
        "Random Challenge": "ကျပန်းစိန်ခေါ်မှု",
        "Welcome!": "ကြိုဆိုပါတယ်။",
        "Category": "အမျိုးအစား",
        "TIME LEFT": "ကျန်ရှိသောအချိန်",
        "SCORE": "ရမှတ်",
        "QUESTION 1": "မေးခွန်း ၁",
        "EASY": "လွယ်ကူ",
        "MEDIUM": "အလယ်အလတ်",
        "HARD": "ခက်ခဲ",
        "Loading question...": "မေးခွန်းကို ဖွင့်နေသည်...",
        "Next": "ရှေ့ဆက်ရန်",
        "Next Question": "နောက်မေးခွန်း",
        "Continue": "ဆက်လုပ်ရန်",
        "View Results": "ရလဒ်ကြည့်ရန်",
        "Submit Answer": "အဖြေတင်သွင်းရန်",
        "Submitting...": "တင်သွင်းနေသည်...",
        "Checking answer...": "အဖြေစစ်ဆေးနေသည်...",
        "Unable to check quiz progress.": "ဉာဏ်စမ်းတိုးတက်မှုကို စစ်ဆေးမရပါ။",
        "Unable to start question timer.": "မေးခွန်းအချိန်မှတ်ကိရိယာကို စတင်မရပါ။",
        "Timer Error": "အချိန်မှတ်ကိရိယာအမှား",
        "Unable to start the question timer. Please return to the room.": "မေးခွန်းအချိန်မှတ်ကိရိယာကို စတင်မရပါ။ အခန်းသို့ပြန်ပါ။",
        "Unable to submit answer.": "အဖြေတင်သွင်းမရပါ။",
        "Question progress is out of sync. Please refresh.": "မေးခွန်းတိုးတက်မှု မကိုက်ညီပါ။ စာမျက်နှာကို ပြန်ဖွင့်ပါ။",
        "You ran out of time for this question.": "ဤမေးခွန်းအတွက် အချိန်ကုန်သွားပါပြီ။",
        "No point earned for this question.": "ဤမေးခွန်းအတွက် အမှတ်မရပါ။",
        "Correct Answer!": "အဖြေမှန်ပါသည်!",
        "Excellent! You earned 1 point.": "အလွန်ကောင်းပါတယ်။ ၁ မှတ်ရရှိပါပြီ။",
        "Your answer is correct.": "သင့်အဖြေမှန်ကန်ပါသည်။",
        "Incorrect Answer": "အဖြေမှားပါသည်",
        "That's not correct.": "အဖြေမမှန်ပါ။",
        "Could not check quiz progress.": "ဉာဏ်စမ်းတိုးတက်မှုကို စစ်ဆေးမရပါ။",
        "Could not recover multiplayer progress:": "အများကစားတိုးတက်မှုကို ပြန်လည်ရယူမရပါ:",
        "Try Again": "ထပ်မံကြိုးစားရန်",
        "Retry Submit": "ပြန်လည်ပေးပို့ရန်",
        "Your progress was recovered. Please try again.": "သင့်တိုးတက်မှုကို ပြန်လည်ရယူပြီးပါပြီ။ ထပ်မံကြိုးစားပါ။",
        "Unable to load next question.": "နောက်မေးခွန်းကို ဖွင့်မရပါ။",
        "Correct!": "မှန်ကန်ပါသည်!",
        "Incorrect!": "မမှန်ပါ!",
        "Time's Up!": "အချိန်ကုန်သွားပါပြီ!",
        "Time's up!": "အချိန်ကုန်သွားပါပြီ!",
        "Excellent! Your answer is correct.": "အလွန်ကောင်းပါတယ်။ သင့်အဖြေမှန်ကန်ပါသည်။",
        "That's not the correct answer.": "ထိုအဖြေသည် မှန်ကန်သောအဖြေ မဟုတ်ပါ။",
        "Correct answer:": "မှန်ကန်သောအဖြေ:",
        "Correct answer": "မှန်ကန်သောအဖြေ",
        "Explanation:": "ရှင်းလင်းချက်:",
        "Result Not Found": "ရလဒ်မတွေ့ပါ",
        "Please complete a quiz first.": "ဦးစွာ ဉာဏ်စမ်းကို ဖြေဆိုပါ။",
        "Unable to Load Result": "ရလဒ်ကို ဖွင့်မရပါ",
        "Please try again.": "ထပ်မံကြိုးစားပါ။",
        "CHALLENGE COMPLETED": "စိန်ခေါ်မှု ပြီးဆုံးပါပြီ",
        "YOUR FINAL SCORE": "သင့်နောက်ဆုံးရမှတ်",
        "Loading result...": "ရလဒ်ကို ဖွင့်နေသည်...",
        "0% correct answers": "မှန်ကန်သောအဖြေ 0%",
        "FINISH TIME": "ပြီးဆုံးချိန်",
        "TIME LIMIT": "အချိန်ကန့်သတ်ချက်",
        "QUESTIONS": "မေးခွန်းများ",
        "CORRECT": "မှန်ကန်",
        "INCORRECT / SKIPPED": "မှား / ကျော်ခဲ့သည်",
        "YOUR SCORE": "သင့်ရမှတ်",
        "LEADERBOARD": "အမှတ်စာရင်း",
        "See how you performed against other players": "အခြားကစားသူများနှင့် သင့်ရလဒ်ကို နှိုင်းယှဉ်ကြည့်ပါ။",
        "All Categories": "အမျိုးအစားအားလုံး",
        "RANK": "အဆင့်",
        "No leaderboard data available.": "အမှတ်စာရင်းအချက်အလက် မရှိပါ။",
        "Cannot load leaderboard. Please check the server connection.": "အမှတ်စာရင်းကို ဖွင့်မရပါ။ ဆာဗာချိတ်ဆက်မှုကို စစ်ဆေးပါ။",
        "Multiplayer Quiz": "အများနှင့်ကစားသည့် ဉာဏ်စမ်း",
        "Challenge your friends, test your knowledge, and compete together!": "သူငယ်ချင်းများနှင့်အတူ အသိပညာကို စမ်းသပ်ပြီး ယှဉ်ပြိုင်လိုက်ပါ။",
        "Compete with your friends and prove your knowledge!": "သူငယ်ချင်းများနှင့် ယှဉ်ပြိုင်ပြီး သင့်အသိပညာကို ပြသပါ။",
        "Create Group": "အဖွဲ့ဖွဲ့ရန်",
        "🎮 Create Group": "🎮 အဖွဲ့ဖွဲ့ရန်",
        "Start a new quiz room and invite your friends using your four-digit Group ID.": "ဉာဏ်စမ်းခန်းအသစ်ဖွင့်ပြီး ဂဏန်းလေးလုံးပါ အဖွဲ့ ID ဖြင့် သူငယ်ချင်းများကို ဖိတ်ခေါ်ပါ။",
        "Your Name": "သင့်အမည်",
        "Quiz Category": "ဉာဏ်စမ်းအမျိုးအစား",
        "Join Group": "အဖွဲ့သို့ဝင်ရန်",
        "👥 Join Group": "👥 အဖွဲ့သို့ဝင်ရန်",
        "Already have a Group ID? Enter it below to join your friends.": "အဖွဲ့ ID ရှိပါသလား။ သူငယ်ချင်းများနှင့်ပူးပေါင်းရန် အောက်တွင်ထည့်ပါ။",
        "Group ID": "အဖွဲ့ ID",
        "Example: 1234": "ဥပမာ - 1234",
        "Copy ID": "ID ကူးယူရန်",
        "Unable to copy Group ID. Please copy it manually.": "အဖွဲ့ ID ကို ကူးယူမရပါ။ ကိုယ်တိုင်ကူးယူပါ။",
        "Copy Failed": "ကူးယူမအောင်မြင်ပါ",
        "Category Changed": "အမျိုးအစားပြောင်းပြီးပါပြီ",
        "Loading Categories": "အမျိုးအစားများကို ဖွင့်နေသည်",
        "Please wait while categories are loading.": "အမျိုးအစားများဖွင့်နေစဉ် စောင့်ပါ။",
        "This group has finished.": "ဤအဖွဲ့၏ဂိမ်း ပြီးဆုံးပါပြီ။",
        "You are the host. You can change the category before starting.": "သင်သည် အိမ်ရှင်ဖြစ်သည်။ မစတင်မီ အမျိုးအစားပြောင်းနိုင်သည်။",
        "Waiting for the host to start the game.": "အိမ်ရှင်ဂိမ်းစတင်သည်အထိ စောင့်နေသည်။",
        "Waiting for at least one more player to join.": "နောက်ထပ်ကစားသူတစ်ဦး အနည်းဆုံးဝင်လာသည်အထိ စောင့်နေသည်။",
        "Everyone is ready! The host can start the game.": "အားလုံးအသင့်ဖြစ်ပါပြီ။ အိမ်ရှင်ဂိမ်းစတင်နိုင်ပါပြီ။",
        "Waiting for all players to become ready.": "ကစားသူအားလုံး အသင့်ဖြစ်သည်အထိ စောင့်နေသည်။",
        "Finished": "ပြီးဆုံးပါပြီ",
        "Change Quiz Category": "ဉာဏ်စမ်းအမျိုးအစားပြောင်းရန်",
        "Choose a new category for everyone in this group.": "ဤအဖွဲ့ရှိသူအားလုံးအတွက် အမျိုးအစားအသစ်ရွေးပါ။",
        "Please select a quiz category.": "ဉာဏ်စမ်းအမျိုးအစားတစ်ခု ရွေးပါ။",
        "This category is already selected.": "ဤအမျိုးအစားကို ရွေးထားပြီးဖြစ်သည်။",
        "Changing...": "ပြောင်းလဲနေသည်...",
        "Category Updated": "အမျိုးအစားပြင်ဆင်ပြီးပါပြီ",
        "Category Change Failed": "အမျိုးအစားပြောင်းလဲမရပါ",
        "Unable to change category.": "အမျိုးအစားပြောင်းလဲမရပါ။",
        "Game started, but questions were not received. Please check the room API in Server.java.": "ဂိမ်းစတင်ခဲ့သော်လည်း မေးခွန်းများမရရှိပါ။ Server.java ရှိ အခန်း API ကို စစ်ဆေးပါ။",
        "Unable to update ready status.": "အသင့်အနေအထားကို ပြင်ဆင်မရပါ။",
        "Unable to check player status.": "ကစားသူအခြေအနေကို စစ်ဆေးမရပါ။",
        "Everyone must be ready before starting.": "မစတင်မီ ကစားသူအားလုံး အသင့်ဖြစ်ရပါမည်။",
        "Unable to start game.": "ဂိမ်းစတင်မရပါ။",
        "Unable to leave group.": "အဖွဲ့မှထွက်မရပါ။",
        "Creating Group...": "အဖွဲ့ဖွဲ့နေသည်...",
        "Joining Group...": "အဖွဲ့သို့ဝင်နေသည်...",
        "Please enter your name.": "သင့်အမည်ကို ထည့်ပါ။",
        "Please enter a valid name.": "မှန်ကန်သောအမည်ကို ထည့်ပါ။",
        "Please select a category.": "အမျိုးအစားတစ်ခု ရွေးပါ။",
        "Please choose another category.": "အခြားအမျိုးအစားတစ်ခု ရွေးပါ။",
        "No Questions Available": "မေးခွန်းမရှိပါ",
        "Connection Error": "ချိတ်ဆက်မှုအမှား",
        "Please select a file first.": "ဦးစွာ ဖိုင်ရွေးပါ။",
        "Please enter a topic with at least 3 characters.": "အနည်းဆုံး အက္ခရာ ၃ လုံးပါသော ခေါင်းစဉ်ထည့်ပါ။",
        "Topic must not exceed 500 characters.": "ခေါင်းစဉ်သည် အက္ခရာ ၅၀၀ ထက် မကျော်ရပါ။",
        "Group ID must contain exactly four digits.": "အဖွဲ့ ID တွင် ဂဏန်းလေးလုံးတိတိ ပါရပါမည်။",
        "File must be between 1 byte and 5 MB.": "ဖိုင်အရွယ်အစားသည် 1 byte မှ 5 MB အတွင်း ဖြစ်ရပါမည်။",
        "Failed to read the selected file.": "ရွေးချယ်ထားသောဖိုင်ကို ဖတ်မရပါ။",
        "Preparing Your Quiz...": "သင့်ဉာဏ်စမ်းကို ပြင်ဆင်နေသည်...",
        "Unable to load categories": "အမျိုးအစားများကို ဖွင့်မရပါ",
        "Could not connect to the quiz server. Please try again later.": "ဉာဏ်စမ်းဆာဗာသို့ ချိတ်ဆက်မရပါ။ နောက်မှ ထပ်ကြိုးစားပါ။",
        "Could not start quiz.": "ဉာဏ်စမ်းစတင်မရပါ။",
        "Server unavailable": "ဆာဗာမရရှိနိုင်ပါ",
        "Multiplayer Waiting Room": "အများကစား စောင့်ဆိုင်းခန်း",
        "Invite your friends, get ready, and start the challenge!": "သူငယ်ချင်းများကို ဖိတ်ခေါ်၊ အသင့်ပြင်ပြီး စိန်ခေါ်မှုကို စတင်ပါ။",
        "GROUP ID": "အဖွဲ့ ID",
        "PLAYERS": "ကစားသူများ",
        "Players in Group": "အဖွဲ့ဝင်ကစားသူများ",
        "Loading...": "ဖွင့်နေသည်...",
        "Loading players...": "ကစားသူများကို ဖွင့်နေသည်...",
        "Waiting for players...": "ကစားသူများကို စောင့်နေသည်...",
        "Waiting for the host...": "အိမ်ရှင်ကို စောင့်နေသည်...",
        "Waiting for all players to finish...": "ကစားသူအားလုံး ပြီးဆုံးသည်အထိ စောင့်နေသည်...",
        "Waiting for other players to finish...": "အခြားကစားသူများ ပြီးဆုံးသည်အထိ စောင့်နေသည်...",
        "Waiting for Other Players": "အခြားကစားသူများကို စောင့်နေသည်",
        "Checking group results...": "အဖွဲ့ရလဒ်များကို စစ်ဆေးနေသည်...",
        "Final Group Ranking": "အဖွဲ့၏နောက်ဆုံးအဆင့်",
        "No players in this group.": "ဤအဖွဲ့တွင် ကစားသူမရှိပါ။",
        "YOU": "သင်",
        "HOST": "အိမ်ရှင်",
        "Copy": "ကူးယူရန်",
        "Change Category": "အမျိုးအစားပြောင်းရန်",
        "⚙️ Change Category": "⚙️ အမျိုးအစားပြောင်းရန်",
        "Change": "ပြောင်းရန်",
        "Ready": "အသင့်ဖြစ်ပြီ",
        "Not Ready": "အသင့်မဖြစ်သေးပါ",
        "Start Game": "ဂိမ်းစတင်ရန်",
        "Starting Game...": "ဂိမ်းစတင်နေသည်...",
        "Leave Group": "အဖွဲ့မှထွက်ရန်",
        "Leaving...": "ထွက်နေသည်...",
        "Leaving Group...": "အဖွဲ့မှထွက်နေသည်...",
        "Back to Group": "အဖွဲ့သို့ပြန်ရန်",
        "Checking Group...": "အဖွဲ့ကို စစ်ဆေးနေသည်...",
        "Exit Group": "အဖွဲ့မှထွက်ရန်",
        "Returning to Group...": "အဖွဲ့သို့ ပြန်နေသည်...",
        "The host has left. You cannot return to this group.": "အိမ်ရှင်ထွက်သွားသောကြောင့် ဤအဖွဲ့သို့ ပြန်ဝင်မရပါ။",
        "Unable to restart the game.": "ဂိမ်းကို ပြန်လည်စတင်မရပါ။",
        "Session Missing": "စက်ရှင်မရှိပါ",
        "Your multiplayer session is missing. Returning to multiplayer.": "သင့်အများကစားစက်ရှင် မရှိပါ။ အများကစားစာမျက်နှာသို့ ပြန်သွားနေသည်။",
        "The host has disconnected. The multiplayer group is no longer available.": "အိမ်ရှင်၏ချိတ်ဆက်မှုပြတ်တောက်သွားပြီး အများကစားအဖွဲ့ကို အသုံးပြုမရတော့ပါ။",
        "Unable to retrieve group results. Please check your connection or exit the group.": "အဖွဲ့ရလဒ်ကို ရယူမရပါ။ ချိတ်ဆက်မှုကို စစ်ဆေးပါ သို့မဟုတ် အဖွဲ့မှထွက်ပါ။",
        "Unable to load group results.": "အဖွဲ့ရလဒ်ကို ဖွင့်မရပါ။",
        "Your multiplayer session was not found.": "သင့်အများကစားစက်ရှင်ကို မတွေ့ပါ။",
        "Unable to load group.": "အဖွဲ့ကို ဖွင့်မရပါ။",
        "Unable to load categories.": "အမျိုးအစားများကို ဖွင့်မရပါ။",
        "Server connection failed:": "ဆာဗာချိတ်ဆက်မှု မအောင်မြင်ပါ:",
        "The host changed the quiz category to": "အိမ်ရှင်သည် ဉာဏ်စမ်းအမျိုးအစားကို ပြောင်းလိုက်သည်",
        "The quiz category is now": "လက်ရှိဉာဏ်စမ်းအမျိုးအစားမှာ",
        "No Change": "မပြောင်းပါ",
        "Group created successfully! Opening waiting room...": "အဖွဲ့ဖွဲ့ပြီးပါပြီ။ စောင့်ဆိုင်းခန်းကို ဖွင့်နေသည်...",
        "Joined successfully! Opening waiting room...": "အဖွဲ့သို့ ဝင်ရောက်ပြီးပါပြီ။ စောင့်ဆိုင်းခန်းကို ဖွင့်နေသည်...",
        "Unable to create group.": "အဖွဲ့ဖွဲ့မရပါ။",
        "Unable to join group.": "အဖွဲ့သို့ ဝင်မရပါ။",
        "The group is ready for another game. Click Back to Group when you are ready.": "အဖွဲ့သည် နောက်ဂိမ်းအတွက် အသင့်ဖြစ်ပါပြီ။ အသင့်ဖြစ်သောအခါ အဖွဲ့သို့ပြန်ရန်ကို နှိပ်ပါ။",
        "The final ranking is ready. You can return to the group whenever you are ready.": "နောက်ဆုံးအဆင့်ရလဒ် အသင့်ဖြစ်ပါပြီ။ အသင့်ဖြစ်သောအခါ အဖွဲ့သို့ပြန်နိုင်ပါသည်။",
        "Unable to notify server about leaving:": "ထွက်ခွာမှုကို ဆာဗာသို့ အသိပေးမရပါ:",
        "CONNECTED": "ချိတ်ဆက်ထားသည်",
        "DISCONNECTED": "ချိတ်ဆက်မှု ပြတ်တောက်သည်",
        "Total time:": "စုစုပေါင်းအချိန်:",
        "Your performance and group ranking": "သင့်ရလဒ်နှင့် အဖွဲ့၏အဆင့်",
        "Custom Quiz Studio": "စိတ်ကြိုက်ဉာဏ်စမ်းဖန်တီးရန်",
        "Custom": "စိတ်ကြိုက်",
        "Quiz Studio": "ဉာဏ်စမ်းဖန်တီးမှု",
        "Turn your learning materials into an interactive quiz. Choose a topic or upload your own document.": "သင်ခန်းစာပစ္စည်းများကို အပြန်အလှန်ဖြေဆိုနိုင်သော ဉာဏ်စမ်းအဖြစ် ပြောင်းပါ။ ခေါင်းစဉ်ရွေးပါ သို့မဟုတ် စာရွက်စာတမ်းတင်ပါ။",
        "Choose Your Source": "အရင်းအမြစ်ရွေးပါ",
        "Where should your quiz questions come from?": "ဉာဏ်စမ်းမေးခွန်းများကို မည်သည့်အရင်းအမြစ်မှ ပြုလုပ်မည်နည်း။",
        "Topic": "ခေါင်းစဉ်",
        "Enter a learning topic": "သင်ယူမည့်ခေါင်းစဉ် ထည့်ပါ",
        "PDF Document": "PDF စာရွက်စာတမ်း",
        "Upload a PDF file": "PDF ဖိုင်တင်ပါ",
        "Text File": "စာသားဖိုင်",
        "Upload a TXT file": "TXT ဖိုင်တင်ပါ",
        "Enter Your Topic": "ခေါင်းစဉ်ထည့်ပါ",
        "Upload PDF Document": "PDF စာရွက်စာတမ်းတင်ပါ",
        "Upload Text Document": "စာသားစာရွက်စာတမ်းတင်ပါ",
        "Select your PDF learning material": "သင်ယူရန် PDF ဖိုင်ရွေးပါ",
        "Select your TXT learning material": "သင်ယူရန် TXT ဖိုင်ရွေးပါ",
        "PDF files only · Maximum 5 MB": "PDF ဖိုင်သာ · အများဆုံး 5 MB",
        "TXT files only · Maximum 5 MB": "TXT ဖိုင်သာ · အများဆုံး 5 MB",
        "Quiz Configuration": "ဉာဏ်စမ်းပြင်ဆင်မှု",
        "Customize your quiz experience.": "ဉာဏ်စမ်းကို သင့်စိတ်ကြိုက်ပြင်ဆင်ပါ။",
        "Number of Questions": "မေးခွန်းအရေအတွက်",
        "Difficulty Level": "အခက်အခဲအဆင့်",
        "10 Questions": "မေးခွန်း ၁၀ ခု",
        "20 Questions": "မေးခွန်း ၂၀ ခု",
        "30 Questions": "မေးခွန်း ၃၀ ခု",
        "Easy": "လွယ်ကူ",
        "Medium": "အလယ်အလတ်",
        "Hard": "ခက်ခဲ",
        "✨ How it works": "✨ အသုံးပြုပုံ",
        "🔢 Number of Questions": "🔢 မေးခွန်းအရေအတွက်",
        "🎯 Difficulty Level": "🎯 အခက်အခဲအဆင့်",
        "Example: Java Object-Oriented Programming, Database Management, Computer Networks...": "ဥပမာ - Java Object-Oriented Programming, Database Management, Computer Networks...",
        "Your selected topic or document will be used to prepare multiple-choice questions with four options. You can then answer questions and view your results.": "သင်ရွေးချယ်ထားသော ခေါင်းစဉ် သို့မဟုတ် စာရွက်စာတမ်းမှ ရွေးချယ်စရာလေးခုပါ မေးခွန်းများကို ပြုလုပ်ပေးမည်။ ဖြေဆိုပြီးနောက် ရလဒ်ကို ကြည့်နိုင်သည်။",
        "Generate Quiz": "ဉာဏ်စမ်းဖန်တီးရန်",
        "✨ Generate Quiz": "✨ ဉာဏ်စမ်းဖန်တီးရန်",
        "Please wait. Your quiz is being prepared...": "ခဏစောင့်ပါ။ သင့်ဉာဏ်စမ်းကို ပြင်ဆင်နေသည်...",
        "Custom Quiz Studio · Learn at your own pace": "စိတ်ကြိုက်ဉာဏ်စမ်း · ကိုယ့်အရှိန်အဟုန်ဖြင့် သင်ယူပါ",
        "Custom AI Quiz": "စိတ်ကြိုက် AI ဉာဏ်စမ်း",
        "Here is your Custom AI Quiz result.": "ဤသည်မှာ သင့်စိတ်ကြိုက် AI ဉာဏ်စမ်းရလဒ်ဖြစ်သည်။",
        "Create Another AI Quiz": "နောက်ထပ် AI ဉာဏ်စမ်းဖန်တီးရန်",
        "Question": "မေးခွန်း",
        "Score:": "ရမှတ်:",
        "Time:": "အချိန်:",
        "s": "စက္ကန့်",
        "Unable to load quiz": "ဉာဏ်စမ်းကို ဖွင့်မရပါ",
        "Quiz session was not found. Please generate a quiz again.": "ဉာဏ်စမ်းစက်ရှင်ကို မတွေ့ပါ။ ဉာဏ်စမ်းကို ထပ်မံဖန်တီးပါ။",
        "Failed to load question.": "မေးခွန်းကို ဖွင့်မရပါ။",
        "Failed to submit answer.": "အဖြေတင်သွင်းမရပါ။",
        "Correct Answers": "မှန်ကန်သောအဖြေများ",
        "Incorrect Answers": "မမှန်သောအဖြေများ",
        "Completion Time": "ပြီးဆုံးချိန်",
        "Accuracy": "တိကျမှု",
        "Quiz Completed!": "ဉာဏ်စမ်းပြီးဆုံးပါပြီ!",
        "Excellent work! You did a great job.": "အလွန်ကောင်းပါတယ်။ သင်ကောင်းစွာ ဖြေဆိုနိုင်ခဲ့သည်။",
        "Good effort! Keep learning and improving.": "ကြိုးစားမှုကောင်းပါတယ်။ ဆက်လက်လေ့လာပြီး တိုးတက်အောင်လုပ်ပါ။",
        "Keep practicing. Every quiz is a learning opportunity.": "ဆက်လက်လေ့ကျင့်ပါ။ ဉာဏ်စမ်းတိုင်းသည် သင်ယူရန်အခွင့်အရေးဖြစ်သည်။",
        "Play Again": "ထပ်မံကစားရန်",
        "Connection Lost": "ချိတ်ဆက်မှု ပြတ်တောက်သွားသည်",
        "Connection Restored": "ချိတ်ဆက်မှု ပြန်လည်ရရှိပြီ",
        "Unable to connect to the quiz server. Please check your connection.": "ဉာဏ်စမ်းဆာဗာသို့ ချိတ်ဆက်မရပါ။ သင့်အင်တာနက်ချိတ်ဆက်မှုကို စစ်ဆေးပါ။",
        "You are connected to the quiz server again.": "ဉာဏ်စမ်းဆာဗာသို့ ပြန်လည်ချိတ်ဆက်နိုင်ပါပြီ။",
        "Your connection to the quiz server has been restored.": "ဉာဏ်စမ်းဆာဗာနှင့် ချိတ်ဆက်မှု ပြန်လည်ရရှိပါပြီ။",
        "Host Disconnected": "အိမ်ရှင်၏ချိတ်ဆက်မှု ပြတ်တောက်သွားသည်",
        "The host has left the group. Your final ranking is still available.": "အိမ်ရှင်သည် အဖွဲ့မှထွက်သွားပါပြီ။ သင့်နောက်ဆုံးအဆင့်ကို ကြည့်နိုင်သေးသည်။",
        "Player Disconnected": "ကစားသူ၏ချိတ်ဆက်မှု ပြတ်တောက်သွားသည်",
        "Unable to connect to server.": "ဆာဗာသို့ ချိတ်ဆက်မရပါ။",
        "Message": "စာတို",
        "Notice": "အသိပေးချက်",
        "Copied!": "ကူးယူပြီးပါပြီ!",
        "Group ID copied successfully.": "အဖွဲ့ ID ကို ကူးယူပြီးပါပြီ။",
        "The game is starting...": "ဂိမ်းစတင်နေသည်...",
        "The game has finished.": "ဂိမ်းပြီးဆုံးပါပြီ။",
        "The host has left the group. The multiplayer room has been closed.": "အိမ်ရှင်အဖွဲ့မှထွက်သွားသောကြောင့် အများကစားခန်းကို ပိတ်လိုက်ပါပြီ။",
        "Leave Group?": "အဖွဲ့မှထွက်မည်လား။",
        "Exit Group?": "အဖွဲ့မှထွက်မည်လား။",
        "Are you sure you want to leave this multiplayer group?": "ဤအဖွဲ့မှ ထွက်ရန် သေချာပါသလား။",
        "Cancel": "မလုပ်တော့ပါ",
        "Heartbeat connection temporarily unavailable.": "ဆာဗာချိတ်ဆက်မှုကို ယာယီမရနိုင်ပါ။",
        "Unable to Load Quiz": "ဉာဏ်စမ်းကို ဖွင့်မရပါ",
        "Quiz Questions Missing": "ဉာဏ်စမ်းမေးခွန်းများ မရှိပါ",
        "Quiz questions were not received correctly.": "ဉာဏ်စမ်းမေးခွန်းများကို မှန်ကန်စွာ လက်ခံရရှိခြင်းမရှိပါ။",
        "Unable to recover quiz progress.": "ဉာဏ်စမ်းတိုးတက်မှုကို ပြန်လည်ရယူမရပါ။",
        "Unable to recover your quiz progress. Please try again.": "ဉာဏ်စမ်းတိုးတက်မှုကို ပြန်လည်ရယူမရပါ။ ထပ်မံကြိုးစားပါ။",
        "Time remaining": "ကျန်ရှိသောအချိန်",
        "Submit": "တင်သွင်းရန်",
        "PERFECT SCORE!": "ရမှတ်အပြည့်ရပါပြီ!",
        "EXCELLENT WORK!": "အလွန်ကောင်းပါတယ်!",
        "GOOD JOB!": "ကောင်းမွန်စွာ ဖြေဆိုနိုင်ပါသည်!",
        "KEEP IMPROVING!": "ဆက်လက်တိုးတက်အောင် ကြိုးစားပါ!",
        "KEEP PRACTICING!": "ဆက်လက်လေ့ကျင့်ပါ!",
        "No players found.": "ကစားသူမတွေ့ပါ။",
        "N/A": "မရနိုင်ပါ",
        "Result not found. Please complete a quiz first.": "ရလဒ်မတွေ့ပါ။ ဦးစွာ ဉာဏ်စမ်းကို ဖြေဆိုပါ။",
        "Invalid result data.": "ရလဒ်အချက်အလက် မမှန်ကန်ပါ။",
        "Unable to display the quiz result.": "ဉာဏ်စမ်းရလဒ်ကို ပြသမရပါ။",
        "Quiz generation failed.": "ဉာဏ်စမ်းဖန်တီးမရပါ။",
        "Server did not return a quiz session.": "ဆာဗာမှ ဉာဏ်စမ်းစက်ရှင်ကို ပြန်မပေးပါ။",
        "Unable to connect to the server.": "ဆာဗာသို့ ချိတ်ဆက်မရပါ။"
    };

    const titleTranslations = {
        "IQNOVA | Player Setup": "IQNOVA | ကစားသူပြင်ဆင်မှု",
        "IQNOVA | Quiz": "IQNOVA | ဉာဏ်စမ်း",
        "IQNOVA | Quiz Result": "IQNOVA | ဉာဏ်စမ်းရလဒ်",
        "IQNOVA | Leaderboard": "IQNOVA | အမှတ်စာရင်း",
        "IQNOVA | Multiplayer": "IQNOVA | အများနှင့်ကစားရန်",
        "IQNOVA | Multiplayer Quiz": "IQNOVA | အများနှင့်ကစားသည့် ဉာဏ်စမ်း",
        "IQNOVA | Multiplayer Results": "IQNOVA | အများကစားရလဒ်များ",
        "IQNOVA | Multiplayer Waiting Room": "IQNOVA | အများကစား စောင့်ဆိုင်းခန်း",
        "IQNOVA | Custom Quiz Studio": "IQNOVA | စိတ်ကြိုက်ဉာဏ်စမ်းဖန်တီးရန်",
        "IQNOVA | Custom AI Quiz": "IQNOVA | စိတ်ကြိုက် AI ဉာဏ်စမ်း",
        "IQNOVA | Custom AI Quiz Result": "IQNOVA | စိတ်ကြိုက် AI ဉာဏ်စမ်းရလဒ်"
    };

    let language = sessionStorage.getItem(languageKey) === "my" ? "my" : "en";
    const excludedContent = "script, style, textarea, #question, #questionText, .question, .answer, .option";
    const bilingualContent =
        "#question, #questionText, .question, .answer, .option, .feedback, " +
        "#modalCorrectAnswer, #modalDetail, " +
        "#category, .category-tag, .mobile-category, #category option, " +
        "#categoryFilter option, #createCategory option, #modalCategorySelect option";

    function normalize(value) {
        return value.replace(/\\s+/g, " ").trim();
    }

    function translateValue(value) {
        const key = normalize(value);
        if (Object.prototype.hasOwnProperty.call(translations, key)) {
            return translations[key];
        }

        let match = key.match(/^Question\\s+(\\d+)(?:\\s*\\/\\s*(\\d+))?$/i);
        if (match) {
            return "မေးခွန်း " + match[1] + (match[2] ? " / " + match[2] : "");
        }

        match = key.match(/^(\\d+)\\s+Questions?$/i);
        if (match) {
            return "မေးခွန်း " + match[1] + " ခု";
        }

        match = key.match(/^Score:\\s*(.+)$/i);
        if (match) {
            return "ရမှတ်: " + match[1];
        }

        match = key.match(/^Correct answer:\\s*(.*)$/i);
        if (match) {
            return "မှန်ကန်သောအဖြေ: " + match[1];
        }

        match = key.match(/^(\\d+)%\\s+correct answers?$/i);
        if (match) {
            return "မှန်ကန်သောအဖြေ " + match[1] + "%";
        }

        match = key.match(/^Group ID (\\d+) copied successfully\\.$/i);
        if (match) {
            return "အဖွဲ့ ID " + match[1] + " ကို ကူးယူပြီးပါပြီ။";
        }

        match = key.match(/^The host changed the quiz category to (.+)\\.$/i);
        if (match) {
            return "အိမ်ရှင်သည် ဉာဏ်စမ်းအမျိုးအစားကို " +
                selectBilingualValue(match[1]) + " သို့ ပြောင်းလိုက်သည်။";
        }

        match = key.match(/^The quiz category is now (.+)\\.$/i);
        if (match) {
            return "ဉာဏ်စမ်းအမျိုးအစားကို " +
                selectBilingualValue(match[1]) + " သို့ ပြောင်းပြီးပါပြီ။";
        }

        match = key.match(/^Successfully prepared (\\d+) questions! Opening your quiz\\.\\.\\.$/i);
        if (match) {
            return "မေးခွန်း " + match[1] + " ခုကို ပြင်ဆင်ပြီးပါပြီ။ ဉာဏ်စမ်းကို ဖွင့်နေသည်...";
        }

        match = key.match(/^Please select a valid (.+) file\\.$/i);
        if (match) {
            return "မှန်ကန်သော " + match[1] + " ဖိုင်ကို ရွေးပါ။";
        }

        match = key.match(/^Welcome,\\s*(.+)!$/i);
        if (match) {
            return match[1] + " ကြိုဆိုပါတယ်!";
        }

        match = key.match(/^Category:\\s*(.+)$/i);
        if (match) {
            return "အမျိုးအစား: " + match[1];
        }

        match = key.match(/^(\\d+)s$/i);
        if (match) {
            return match[1] + " စက္ကန့်";
        }

        return null;
    }

    function isExcluded(element) {
        return element && element.closest(excludedContent + ", #languageToggle");
    }

    function containsMyanmar(value) {
        for (let index = 0; index < value.length; index++) {
            const code = value.charCodeAt(index);
            if (code >= 0x1000 && code <= 0x109F) {
                return true;
            }
        }
        return false;
    }

    function selectBilingualValue(value) {
        const parts = value.trim().split(/\\s+\\/\\s+/);
        const myanmarIndex = parts.findIndex(containsMyanmar);
        if (myanmarIndex < 1) {
            return value;
        }

        return language === "my"
            ? parts.slice(myanmarIndex).join(" / ")
            : parts.slice(0, myanmarIndex).join(" / ");
    }

    function selectBilingualText(node) {
        if (!node.parentElement ||
                !node.parentElement.closest(bilingualContent)) {
            return false;
        }

        const original = node.nodeValue;
        const parts = original.trim().split(/\\s+\\/\\s+/);
        const myanmarIndex = parts.findIndex(containsMyanmar);
        if (myanmarIndex < 1) {
            return false;
        }

        const english = parts.slice(0, myanmarIndex).join(" / ");
        const myanmar = parts.slice(myanmarIndex).join(" / ");
        let selected = english;
        if (language === "my") {
            if (english.indexOf("Correct answer:") === 0) {
                selected = translateValue("Correct answer:") + " " + myanmar;
            } else {
                const answerLabel = english.match(/^([A-D]\\.)\\s*/i);
                selected = (answerLabel ? answerLabel[1] + " " : "") + myanmar;
            }
        }

        const leading = original.match(/^\\s*/)[0];
        const trailing = original.match(/\\s*$/)[0];
        node.nodeValue = leading + selected + trailing;
        return true;
    }

    function translateTextNode(node) {
        if (selectBilingualText(node)) {
            return;
        }

        if (language !== "my" || !node.parentElement ||
                (isExcluded(node.parentElement) &&
                        normalize(node.nodeValue) !== "Loading question...")) {
            return;
        }

        const original = node.nodeValue;
        const translated = translateValue(original);
        if (translated !== null) {
            const leading = original.match(/^\\s*/)[0];
            const trailing = original.match(/\\s*$/)[0];
            node.nodeValue = leading + translated + trailing;
        }
    }

    function translateTree(root) {
        if (root.nodeType === Node.TEXT_NODE) {
            translateTextNode(root);
            return;
        }

        const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
        let node;
        while ((node = walker.nextNode())) {
            translateTextNode(node);
        }

        if (language !== "my") {
            return;
        }

        const elements = [];
        if (root.nodeType === Node.ELEMENT_NODE) {
            elements.push(root);
        }
        elements.push.apply(elements, root.querySelectorAll("*"));

        elements.forEach(function(element) {
            if (isExcluded(element)) {
                return;
            }

            ["placeholder", "title", "aria-label"].forEach(function(attribute) {
                const value = element.getAttribute(attribute);
                if (value) {
                    const translated = translateValue(value);
                    if (translated !== null) {
                        element.setAttribute(attribute, translated);
                    }
                }
            });
        });
    }

    function applyLanguage() {
        language = sessionStorage.getItem(languageKey) === "my" ? "my" : "en";
        document.documentElement.lang = language;

        if (language === "my") {
            const translatedTitle = titleTranslations[document.title];
            if (translatedTitle) {
                document.title = translatedTitle;
            }
        }

        const toggle = document.getElementById("languageToggle");
        if (toggle) {
            toggle.setAttribute("aria-label", "Language");
            toggle.querySelectorAll("[data-language]").forEach(function(button) {
                button.classList.toggle(
                    "active",
                    button.dataset.language === language
                );
                button.setAttribute(
                    "aria-pressed",
                    button.dataset.language === language ? "true" : "false"
                );
                button.onclick = function() {
                    sessionStorage.setItem(languageKey, button.dataset.language);
                    location.reload();
                };
            });
        }

        let style = document.getElementById("iqnova-font-support");
        if (!style) {
            style = document.createElement("style");
            style.id = "iqnova-font-support";
            style.textContent = `
                body, button, input, select, textarea {
                    font-family: Inter, "Noto Sans Myanmar", "Myanmar Text",
                        "Myanmar3", Arial, sans-serif !important;
                }
                html[lang="my"] body,
                html[lang="my"] button,
                html[lang="my"] input,
                html[lang="my"] select,
                html[lang="my"] textarea {
                    font-family: "Noto Sans Myanmar", "Myanmar Text",
                        "Myanmar3", sans-serif !important;
                }
                html[lang="my"] body {
                    line-height: 1.7;
                }
            `;
            document.head.appendChild(style);
        }
        translateTree(document.body);
    }

    applyLanguage();

    const observer = new MutationObserver(function(mutations) {
        mutations.forEach(function(mutation) {
            if (mutation.type === "characterData") {
                translateTree(mutation.target.parentElement);
            } else {
                mutation.addedNodes.forEach(function(node) {
                    if (node.nodeType === Node.ELEMENT_NODE ||
                            node.nodeType === Node.TEXT_NODE) {
                        translateTree(node);
                    }
                });
                if (mutation.type === "attributes") {
                    translateTree(mutation.target);
                }
            }
        });
    });

    observer.observe(document.body, {
        subtree: true,
        childList: true,
        characterData: true,
        attributes: true,
        attributeFilter: ["placeholder", "title", "aria-label"]
    });
})();
</script>
""";
    }
}
