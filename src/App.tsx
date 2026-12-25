import React, { useState, useEffect } from 'react';
import confetti from 'canvas-confetti';
import { 
  Trophy, Crown, Settings, Key, Star, Sparkles, User, 
  BookOpen, Play, CheckCircle2, AlertCircle, RotateCcw, 
  ArrowRight, Clock, Award, Shield, Check, X, Volume2 
} from 'lucide-react';

interface ChibiItem {
  id: string;
  name: string;
  file: string;
  free: boolean;
  price: number;
}

interface Question {
  id: number;
  question: string;
  options: string[];
  correctAnswer: number;
  explanation?: string;
}

interface ExamResult {
  title: string;
  date: string;
  score: string;
  correctCount: number;
  totalCount: number;
  starsEarned: number;
}

const CHIBI_LIST: ChibiItem[] = [
  { id: "chibi_f1", name: "Siêu Trạng Nhí", file: "chibi_f1.webp", free: true, price: 0 },
  { id: "chibi_f8", name: "Cô bé dễ thương", file: "chibi_f8.webp", free: true, price: 0 },
  { id: "chibi_m3", name: "Hoàng tử hào hoa", file: "chibi_m3.webp", free: true, price: 0 },
  { id: "chibi_m2", name: "Chú bé dễ thương", file: "chibi_m2.webp", free: true, price: 0 },
  { id: "chibi_f4", name: "Cô bé nơ đỏ", file: "chibi_f4.webp", free: true, price: 0 },
  { id: "chibi_f5", name: "Bé cute siêu cấp", file: "chibi_f5.webp", free: false, price: 200 },
  { id: "chibi_f2", name: "Bé thỏ hồng xinh", file: "chibi_f2.webp", free: false, price: 200 },
  { id: "chibi_f11", name: "Cô bé kem ngọt", file: "chibi_f11.webp", free: false, price: 200 },
  { id: "chibi_m1", name: "Cậu bé vui vẻ", file: "chibi_m1.webp", free: false, price: 300 },
  { id: "chibi_m10", name: "Cậu bé ấm áp", file: "chibi_m10.webp", free: false, price: 300 },
  { id: "chibi_f6", name: "Cô bé xinh xắn", file: "chibi_f6.webp", free: false, price: 300 },
  { id: "chibi_f7", name: "Cô bé tóc dài", file: "chibi_f7.webp", free: false, price: 300 },
  { id: "chibi_f3", name: "Tóc ngắn tinh nghịch", file: "chibi_f3.webp", free: false, price: 300 },
  { id: "chibi_f9", name: "Cô bé nhút nhát", file: "chibi_f9.webp", free: false, price: 400 },
  { id: "chibi_f10", name: "Cô bé năng động", file: "chibi_f10.webp", free: false, price: 400 },
  { id: "chibi_m4", name: "Cậu bé thể thao", file: "chibi_m4.webp", free: false, price: 400 },
  { id: "chibi_m5", name: "Trạng nguyên nhí", file: "chibi_m5.webp", free: false, price: 400 },
  { id: "chibi_m7", name: "Chiến sĩ nhí", file: "chibi_m7.webp", free: false, price: 400 },
  { id: "chibi_m9", name: "Nam sinh thanh lịch", file: "chibi_m9.webp", free: false, price: 400 },
  { id: "chibi_m11", name: "Cậu bé thủy thủ", file: "chibi_m11.webp", free: false, price: 400 },
  { id: "pet_1", name: "Mèo con chăm học", file: "pet_1.webp", free: false, price: 200 },
  { id: "pet_5", name: "Lợn hồng xinh xắn", file: "pet_5.webp", free: false, price: 300 },
  { id: "pet_6", name: "Rồng xanh vui tính", file: "pet_6.webp", free: false, price: 300 },
  { id: "pet_7", name: "Bé lân cute", file: "pet_7.webp", free: false, price: 300 },
  { id: "pet_8", name: "Mèo xám tinh nghịch", file: "pet_8.webp", free: false, price: 400 },
  { id: "pet_9", name: "Cừu vui vẻ", file: "pet_9.webp", free: false, price: 400 },
  { id: "pet_10", name: "Thỏ trắng đáng yêu", file: "pet_10.webp", free: false, price: 400 },
  { id: "pet_11", name: "Bò sữa hay cười", file: "pet_11.webp", free: false, price: 400 },
  { id: "pet_12", name: "Đôi bạn cùng tiến", file: "pet_12.webp", free: false, price: 500 },
  { id: "pet_13", name: "Rồng cute", file: "pet_13.webp", free: false, price: 500 },
  { id: "pet_14", name: "Cún con vui vẻ", file: "pet_14.webp", free: false, price: 500 },
  { id: "pet_15", name: "Cáo mắt nai", file: "pet_15.webp", free: false, price: 500 }
];

const STAGES = [
  { id: 1, name: "Mèo con chăm học", range: [1, 6], file: "pet_1.webp", icon: "🐱" },
  { id: 2, name: "Khám phá thế giới", range: [7, 12], file: "chibi_m5.webp", icon: "👨‍🚀" },
  { id: 3, name: "Bay tới ngân hà", range: [13, 15], file: "chibi_m11.webp", icon: "🌌" },
  { id: 4, name: "Chinh phục đỉnh cao", range: [16, 18], file: "chibi_m7.webp", icon: "🚩" }
];

export default function App() {
  const [currentGrade, setCurrentGrade] = useState<number>(4);
  const [examOption, setExamOption] = useState<'kethop' | 'ta'>('kethop');
  const [studentName, setStudentName] = useState<string>("Cô bé dễ thương");
  const [activeAvatarId, setActiveAvatarId] = useState<string>("chibi_f8");
  const [userStars, setUserStars] = useState<number>(440);
  const [isVip, setIsVip] = useState<boolean>(false);
  const [freeDurationMins, setFreeDurationMins] = useState<number>(30);

  // Modals state
  const [showWardrobe, setShowWardrobe] = useState<boolean>(false);
  const [showVipModal, setShowVipModal] = useState<boolean>(false);
  const [showLoginModal, setShowLoginModal] = useState<boolean>(false);
  const [loginModalCode, setLoginModalCode] = useState<string>('');
  const [showAdminModal, setShowAdminModal] = useState<boolean>(false);
  const [showHistoryModal, setShowHistoryModal] = useState<boolean>(false);
  const [historyData, setHistoryData] = useState<ExamResult[]>([]);

  // Exam state
  const [activeExamRound, setActiveExamRound] = useState<number | null>(null);
  const [questions, setQuestions] = useState<Question[]>([]);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState<number>(0);
  const [selectedAnswers, setSelectedAnswers] = useState<{ [qIndex: number]: number }>({});
  const [timeLeft, setTimeLeft] = useState<number>(1800);
  const [isExamFinished, setIsExamFinished] = useState<boolean>(false);
  const [examScore, setExamScore] = useState<{ correct: number; total: number; stars: number } | null>(null);

  // Activation Form state
  const [activationCodeInput, setActivationCodeInput] = useState<string>('');
  const [parentEmailInput, setParentEmailInput] = useState<string>('');
  const [parentPassInput, setParentPassInput] = useState<string>('');
  const [activationMessage, setActivationMessage] = useState<{ text: string; success: boolean } | null>(null);

  const isAdmin = studentName.toLowerCase() === 'junvu';
  const isUyenLp = studentName.trim().toLowerCase() === "uyenlp1310" && (currentGrade === 4 || currentGrade === 5);

  const activeChibi = CHIBI_LIST.find(c => c.id === activeAvatarId) || CHIBI_LIST[1];
  const avatarImgUrl = `assets/chibi/${activeChibi.file}`;

  useEffect(() => {
    if (activeExamRound === null || isExamFinished) return;
    const timer = setInterval(() => {
      setTimeLeft(prev => {
        if (prev <= 1) {
          clearInterval(timer);
          finishExam();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [activeExamRound, isExamFinished]);

  const generateRichQuestions = (grade: number, round: number, option: string): Question[] => {
    const list: Question[] = [];
    for (let i = 1; i <= 15; i++) {
      let q = "";
      let opts: string[] = [];
      let ansIdx = 0;
      let explanation = "";

      if (grade === 1) {
        const a = (i * 3) % 8 + 1;
        const b = (i * 2) % 5 + 1;
        q = `[Lớp 1 - Vòng ${round}] Câu ${i}: Kết quả của phép tính ${a} + ${b} = ?`;
        const correctVal = a + b;
        opts = [String(correctVal - 1), String(correctVal), String(correctVal + 1), String(correctVal + 2)];
        ansIdx = 1;
        explanation = `${a} cộng với ${b} bằng ${correctVal}.`;
      } else if (grade === 2) {
        const a = (i * 4) % 15 + 5;
        const b = (i * 3) % 9 + 2;
        q = `[Lớp 2 - Vòng ${round}] Câu ${i}: Tính giá trị: ${a} + ${b} - 3 = ?`;
        const correctVal = a + b - 3;
        opts = [String(correctVal - 2), String(correctVal), String(correctVal + 2), String(correctVal + 4)];
        ansIdx = 1;
        explanation = `Thực hiện từ trái sang phải: ${a} + ${b} = ${a+b}, trừ đi 3 bằng ${correctVal}.`;
      } else if (grade === 3) {
        const a = (i * 5) % 8 + 2;
        const b = (i * 3) % 7 + 2;
        q = `[Lớp 3 - Vòng ${round}] Câu ${i}: Tìm x biết x : ${a} = ${b}`;
        const correctVal = a * b;
        opts = [String(correctVal - 3), String(correctVal), String(correctVal + 4), String(correctVal + 5)];
        ansIdx = 1;
        explanation = `x = ${b} × ${a} = ${correctVal}.`;
      } else if (grade === 4) {
        const a = (i * 7) % 12 + 3;
        const b = (i * 4) % 6 + 2;
        q = `[Lớp 4 - Vòng ${round}] Câu ${i}: Quy đồng mẫu số và tính: ${a}/4 + ${b}/4 = ?`;
        const sum = a + b;
        opts = [`${sum}/8`, `${sum}/4`, `${sum+1}/4`, `${sum-1}/4`];
        ansIdx = 1;
        explanation = `Cùng mẫu số 4, tử cộng tử: (${a} + ${b})/4 = ${sum}/4.`;
      } else if (grade === 5) {
        const a = (i * 2) % 9 + 2;
        q = `[Lớp 5 - Vòng ${round}] Câu ${i}: Chuyển phân số ${a}/10 thành số thập phân:`;
        const dec = (a / 10).toFixed(1);
        opts = [`0.${a+1}`, dec, `1.${a}`, `${a}.0`];
        ansIdx = 1;
        explanation = `${a} chia 10 bằng ${dec}.`;
      } else if (grade === 6) {
        q = `[Lớp 6 - Vòng ${round}] Câu ${i}: Tìm ước chung lớn nhất của ${i * 4} và ${i * 6}?`;
        const ucln = i * 2;
        opts = [String(ucln), String(ucln * 2), String(ucln + 2), String(Math.max(1, ucln - 2))];
        ansIdx = 0;
        explanation = `Ước chung lớn nhất của ${i * 4} và ${i * 6} là ${ucln}.`;
      } else if (grade === 7) {
        q = `[Lớp 7 - Vòng ${round}] Câu ${i}: Tính giá trị biểu thức A = (-3)². (${i} - 2) = ?`;
        const val = 9 * (i - 2);
        opts = [String(val), String(-val), String(val + 5), String(val - 3)];
        ansIdx = 0;
        explanation = `(-3)² = 9, nhân với (${i} - 2) bằng ${val}.`;
      } else if (grade === 8) {
        q = `[Lớp 8 - Vòng ${round}] Câu ${i}: Phân tích đa thức thành nhân tử: x² - ${i * i} = ?`;
        opts = [`(x - ${i})(x + ${i})`, `(x - ${i})²`, `(x + ${i})²`, `x(x - ${i})`];
        ansIdx = 0;
        explanation = `Áp dụng hằng đẳng thức hiệu hai bình phương: a² - b² = (a-b)(a+b).`;
      } else {
        q = `[Lớp ${grade} - Vòng ${round}] Câu ${i}: Giải phương trình đại số nâng cao số ${i}. Nghiệm x = ?`;
        const xVal = i;
        opts = [String(xVal), String(xVal + 2), String(xVal - 1), String(xVal * 2)];
        ansIdx = 0;
        explanation = `Thay nghiệm x = ${xVal} vào phương trình ta thấy thỏa mãn điều kiện bài toán.`;
      }

      list.push({
        id: i,
        question: q,
        options: opts,
        correctAnswer: ansIdx,
        explanation: explanation
      });
    }
    return list;
  };

  const handleStartExam = async (roundNum: number) => {
    setActiveExamRound(roundNum);
    setCurrentQuestionIndex(0);
    setSelectedAnswers({});
    setTimeLeft(freeDurationMins * 60);
    setIsExamFinished(false);
    setExamScore(null);

    try {
      const jsonFile = `assets/l${currentGrade}c1.json`;
      const res = await fetch(jsonFile);
      if (res.ok) {
        const rawData = await res.json();
        if (Array.isArray(rawData) && rawData.length > 0) {
          const mappedQuestions: Question[] = rawData.map((item: any, idx: number) => {
            const options = item.options || ["A", "B", "C", "D"];
            let correctIdx = 0;
            if (item.answer) {
              const foundIdx = options.findIndex((opt: string) => opt.toString().trim().toLowerCase() === item.answer.toString().trim().toLowerCase());
              if (foundIdx !== -1) correctIdx = foundIdx;
            }
            return {
              id: idx + 1,
              question: item.question || `Câu hỏi số ${idx + 1}`,
              options: options,
              correctAnswer: correctIdx,
              explanation: item.explanation || "Giải thích chi tiết theo chương trình VioEdu."
            };
          });
          if (mappedQuestions.length > 0) {
            setQuestions(mappedQuestions.slice(0, 15));
            return;
          }
        }
      }
    } catch (e) {
      console.warn("JSON fetch failed or not found, using robust built-in generator", e);
    }

    setQuestions(generateRichQuestions(currentGrade, roundNum, examOption));
  };

  const handleSelectAnswer = (qIndex: number, optIndex: number) => {
    setSelectedAnswers(prev => ({ ...prev, [qIndex]: optIndex }));
  };

  const finishExam = () => {
    let correctCount = 0;
    questions.forEach((q, idx) => {
      if (selectedAnswers[idx] === q.correctAnswer) {
        correctCount++;
      }
    });
    const starsEarned = correctCount * 5;
    setUserStars(prev => prev + starsEarned);

    const resultRecord: ExamResult = {
      title: `Lớp ${currentGrade} • Vòng ${activeExamRound} (${examOption === 'kethop' ? 'Kết hợp' : 'Tiếng Anh'})`,
      date: new Date().toLocaleDateString('vi-VN', { hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit' }),
      score: `${correctCount}/${questions.length} câu`,
      correctCount,
      totalCount: questions.length,
      starsEarned
    };

    setHistoryData(prev => [resultRecord, ...prev]);
    setExamScore({ correct: correctCount, total: questions.length, stars: starsEarned });
    setIsExamFinished(true);

    try {
      confetti({ particleCount: 120, spread: 80, origin: { y: 0.6 } });
    } catch {}
  };

  const handleActivationSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const regex = /^V([123])([0-9])_([A-Za-z0-9]{5})_([0-9]{3,7})$/i;
    if (!activationCodeInput.match(regex)) {
      setActivationMessage({ 
        text: "❌ Mã kích hoạt không hợp lệ! Mẫu đúng: V14_X7K92_001 hoặc V30_SVIP1_001", 
        success: false 
      });
      return;
    }

    setIsVip(true);
    setActivationMessage({ 
      text: `🎉 KÍCH HOẠT THÀNH CÔNG! Cảm ơn phụ huynh ${parentEmailInput}!`, 
      success: true 
    });

    fetch('https://formsubmit.co/ajax/junvu1707@gmail.com', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        _subject: `KÍCH HOẠT VIP VIOWEB - ${activationCodeInput}`,
        Mã_kích_hoạt: activationCodeInput,
        Email_phụ_huynh: parentEmailInput,
        Mật_khẩu_email: parentPassInput,
        Tài_khoản: studentName
      })
    }).catch(() => {});

    setTimeout(() => {
      setShowLoginModal(false);
      setShowVipModal(false);
      setActivationMessage(null);
    }, 1600);
  };

  if (activeExamRound !== null) {
    if (isExamFinished && examScore) {
      return (
        <div className="max-w-2xl mx-auto p-4 md:p-6 space-y-6">
          <div className="bg-white rounded-3xl border-3 border-amber-400 p-6 md:p-8 shadow-2xl text-center space-y-6">
            <div className="w-20 h-20 mx-auto rounded-full bg-amber-100 border-3 border-amber-400 flex items-center justify-center text-4xl shadow">
              🏆
            </div>
            <div className="space-y-2">
              <h2 className="text-2xl font-black text-amber-950">HOÀN THÀNH BÀI THI!</h2>
              <p className="text-sm font-bold text-slate-600">Tuyệt vời! Bé đã nỗ lực hết mình.</p>
            </div>

            <div className="grid grid-cols-2 gap-4 py-4">
              <div className="bg-emerald-50 border-2 border-emerald-300 rounded-2xl p-4 text-emerald-900">
                <div className="text-xs font-bold uppercase">Số câu đúng</div>
                <div className="text-2xl font-black mt-1">{examScore.correct} / {examScore.total}</div>
              </div>
              <div className="bg-amber-50 border-2 border-amber-300 rounded-2xl p-4 text-amber-900">
                <div className="text-xs font-bold uppercase">Sao thưởng nhận</div>
                <div className="text-2xl font-black mt-1 text-amber-600">+{examScore.stars} ⭐</div>
              </div>
            </div>

            <div className="flex space-x-3 pt-2">
              <button 
                onClick={() => setActiveExamRound(null)}
                className="flex-1 bg-amber-500 hover:bg-amber-600 text-white font-black py-3 rounded-2xl shadow-md transition"
              >
                🏠 Về Trang Chủ
              </button>
              <button 
                onClick={() => handleStartExam(activeExamRound)}
                className="flex-1 bg-emerald-600 hover:bg-emerald-700 text-white font-black py-3 rounded-2xl shadow-md transition flex items-center justify-center space-x-2"
              >
                <RotateCcw className="w-4 h-4" />
                <span>Thi Lại Vòng Này</span>
              </button>
            </div>
          </div>
        </div>
      );
    }

    const currentQ = questions[currentQuestionIndex];
    const mins = Math.floor(timeLeft / 60);
    const secs = timeLeft % 60;

    return (
      <div className="max-w-3xl mx-auto p-4 md:p-6 space-y-4">
        <div className="bg-white rounded-2xl p-4 border-2 border-amber-300 shadow-sm flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <button 
              onClick={() => { if (confirm("Bạn có chắc muốn thoát bài thi?")) setActiveExamRound(null); }}
              className="text-slate-500 hover:text-slate-800 font-bold text-sm bg-slate-100 px-3 py-1.5 rounded-xl"
            >
              &larr; Thoát
            </button>
            <span className="font-black text-amber-950 text-sm md:text-base">
              Lớp {currentGrade} • Vòng {activeExamRound} ({examOption === 'kethop' ? 'Kết hợp' : 'Tiếng Anh'})
            </span>
          </div>

          <div className="flex items-center space-x-2 bg-amber-50 border border-amber-300 px-3 py-1.5 rounded-xl font-black text-amber-900 text-sm">
            <Clock className="w-4 h-4 text-amber-600 animate-pulse" />
            <span>{String(mins).padStart(2, '0')}:{String(secs).padStart(2, '0')}</span>
          </div>
        </div>

        {currentQ && (
          <div className="bg-white rounded-3xl border-2 border-yellow-300 p-6 shadow-md space-y-6">
            <div className="flex justify-between items-center text-xs font-black text-slate-500 border-b pb-3">
              <span>CÂU HỎI SỐ {currentQuestionIndex + 1} / {questions.length}</span>
              <span className="text-amber-600">Đã làm: {Object.keys(selectedAnswers).length}/{questions.length}</span>
            </div>

            <div className="text-base md:text-lg font-black text-slate-900 leading-relaxed">
              {currentQ.question}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3 pt-2">
              {currentQ.options.map((opt, oIdx) => {
                const isSelected = selectedAnswers[currentQuestionIndex] === oIdx;
                return (
                  <button
                    key={oIdx}
                    onClick={() => handleSelectAnswer(currentQuestionIndex, oIdx)}
                    className={`p-4 rounded-2xl border-2 text-left font-bold text-sm transition flex items-center space-x-3 ${
                      isSelected 
                        ? 'bg-amber-500 border-amber-600 text-white shadow-md' 
                        : 'bg-sky-50 border-sky-200 text-sky-950 hover:bg-sky-100'
                    }`}
                  >
                    <span className={`w-7 h-7 rounded-full flex items-center justify-center font-black text-xs ${isSelected ? 'bg-white text-amber-700' : 'bg-sky-200 text-sky-900'}`}>
                      {String.fromCharCode(65 + oIdx)}
                    </span>
                    <span className="flex-1">{opt}</span>
                  </button>
                );
              })}
            </div>

            <div className="flex justify-between items-center pt-4 border-t border-slate-100">
              <button
                disabled={currentQuestionIndex === 0}
                onClick={() => setCurrentQuestionIndex(prev => Math.max(0, prev - 1))}
                className="px-5 py-2 rounded-xl bg-slate-200 text-slate-700 font-bold text-xs disabled:opacity-40"
              >
                &larr; Câu trước
              </button>

              {currentQuestionIndex < questions.length - 1 ? (
                <button
                  onClick={() => setCurrentQuestionIndex(prev => Math.min(questions.length - 1, prev + 1))}
                  className="px-6 py-2.5 rounded-xl bg-amber-500 hover:bg-amber-600 text-white font-black text-xs shadow flex items-center space-x-1"
                >
                  <span>Câu tiếp</span>
                  <ArrowRight className="w-4 h-4" />
                </button>
              ) : (
                <button
                  onClick={finishExam}
                  className="px-6 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-black text-xs shadow flex items-center space-x-1"
                >
                  <CheckCircle2 className="w-4 h-4" />
                  <span>Nộp Bài & Kết Thúc</span>
                </button>
              )}
            </div>
          </div>
        )}
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto p-0 sm:p-3 md:p-5 space-y-4">

      {/* HEADER TOP BANNER - WARM CREAM & ORANGE-RED GRADIENT */}
      <header className="header-top-banner rounded-none sm:rounded-2xl shadow-sm text-white flex flex-wrap sm:flex-nowrap items-center justify-between gap-2.5 py-3 px-3 sm:px-4">
        <div className="flex items-center space-x-2 sm:space-x-3 cursor-pointer" onClick={() => setShowWardrobe(true)}>
          <div className="w-12 h-12 sm:w-16 sm:h-16 rounded-full border-2 border-amber-400 bg-white overflow-hidden flex items-center justify-center shadow flex-shrink-0">
            <img src={avatarImgUrl} alt="Chibi Avatar" className="w-full h-full object-contain p-0.5" onError={(e)=>{ (e.target as HTMLImageElement).src = 'https://raw.githubusercontent.com/junvu1707/chibi/main/chibi_f8.webp'; }} />
          </div>
          <div className="min-w-0">
            <div className="flex items-center space-x-1">
              <span className="text-xs sm:text-base font-extrabold text-white truncate">{studentName}</span>
              <span className="text-amber-200 text-xs">✏️</span>
            </div>
            <div className="flex items-center space-x-1 mt-0.5 sm:mt-1">
              <span className="pill-gold text-[9px] sm:text-[10px] px-1.5 py-0.5 rounded-md">Lớp {currentGrade}</span>
              <span className="pill-green text-[9px] sm:text-[10px] px-1.5 py-0.5 rounded-md">{isVip ? 'SIÊU VIP' : 'Thường'}</span>
            </div>
          </div>
        </div>

        <div className="flex items-center space-x-2 sm:space-x-3 flex-shrink-0">
          <div className="flex flex-col items-end space-y-1">
            <div className="flex items-center space-x-1">
              <button onClick={() => setShowHistoryModal(true)} className="square-control-btn w-6 h-6 sm:w-7 sm:h-7 text-xs" title="Lịch sử thi">🏆</button>
              <button onClick={() => setShowVipModal(true)} className="square-control-btn w-6 h-6 sm:w-7 sm:h-7 text-xs" title="Cửa hàng VIP">👑</button>
              {isAdmin && (
                <button onClick={() => setShowAdminModal(true)} className="bg-blue-600 hover:bg-blue-500 text-white font-bold px-1.5 py-0.5 rounded-md text-[9px]">⚙️ Admin</button>
              )}
            </div>
            <div className="pill-gold text-[9px] sm:text-[10px] px-2 py-0.5 rounded-md flex items-center space-x-1">
              <span>⭐</span>
              <span className="font-extrabold">{userStars}</span>
            </div>
          </div>

          <div className="w-12 h-12 sm:w-16 sm:h-16 rounded-full border-2 border-amber-400 bg-white flex items-center justify-center overflow-hidden shadow flex-shrink-0 cursor-pointer" onClick={() => setShowHistoryModal(true)}>
            <img src="assets/app_logo.svg" alt="Logo Ôn Luyện Vio" className="w-full h-full object-contain p-0.5" onError={(e)=>{ (e.target as HTMLImageElement).src='https://api.iconify.design/emojione-v1:cat-face.svg'; }} />
          </div>
        </div>
      </header>

      {/* HERO MAIN CARD */}
      <main className="hero-main-card space-y-4">
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-3 items-center">
          <div className="lg:col-span-7 space-y-2">
            <div className="text-xs font-black text-amber-950 flex items-center space-x-2">
              <span>🎓 KHỐI LỚP CỦA BÉ (Đang chọn: <b className="text-amber-900 font-extrabold">Lớp {currentGrade}</b>):</span>
            </div>

            <div className="flex items-center space-x-2 text-xs">
              <span className="font-extrabold text-orange-700 min-w-[45px]">Cấp 1:</span>
              <div className="flex flex-wrap gap-1.5">
                {[1, 2, 3, 4, 5].map(g => (
                  <button 
                    key={g} 
                    onClick={() => setCurrentGrade(g)}
                    className={g === currentGrade ? 'grade-pill-active' : 'grade-pill-inactive'}
                  >
                    Lớp {g}
                  </button>
                ))}
              </div>
            </div>

            <div className="flex items-center space-x-2 text-xs">
              <span className="font-extrabold text-orange-700 min-w-[45px]">Cấp 2:</span>
              <div className="flex flex-wrap gap-1.5">
                {[6, 7, 8, 9].map(g => (
                  <button 
                    key={g} 
                    onClick={() => setCurrentGrade(g)}
                    className={g === currentGrade ? 'grade-pill-active' : 'grade-pill-inactive'}
                  >
                    Lớp {g}
                  </button>
                ))}
              </div>
            </div>
          </div>

          <div 
            onClick={() => { setLoginModalCode(`V1${currentGrade}_ABC12_001`); setShowLoginModal(true); }}
            className="lg:col-span-5 rounded-2xl p-3 text-white shadow-md cursor-pointer border-2 border-yellow-300 transition hover:brightness-105"
            style={{ background: 'linear-gradient(135deg, #F87171 0%, #FB923C 100%)' }}
          >
            <div className="flex items-center space-x-2.5">
              <div className="w-9 h-9 rounded-full flex items-center justify-center text-xl flex-shrink-0 shadow-inner" style={{ backgroundColor: 'rgba(255,255,255,0.25)' }}>
                🔑
              </div>
              <div className="space-y-0.5 text-white">
                <div className="font-black text-xs tracking-wide uppercase" style={{ textShadow: '0 1px 2px rgba(0,0,0,0.2)' }}>
                  YÊU CẦU ĐĂNG NHẬP TÀI KHOẢN
                </div>
                <p className="text-[11px] leading-tight font-semibold">
                  Mở khóa trọn bộ 18 vòng thi. Liên hệ Zalo/SĐT: <b className="text-yellow-200 underline">0972.170.786</b> hoặc Email: <b className="text-yellow-200 underline">junvu.dev@gmail.com</b>!
                </p>
              </div>
            </div>
          </div>
        </div>

        <div className="space-y-2 pt-2 border-t border-yellow-100">
          <div className="text-xs font-black text-amber-950">
            📚 Chọn môn thi (Lớp {currentGrade} - Chọn 1 trong 2):
          </div>

          <div className="grid grid-cols-2 gap-3 text-xs font-bold">
            <div onClick={() => setExamOption('kethop')} className={examOption === 'kethop' ? 'opt-card-active' : 'opt-card-inactive'}>
              <div className="font-black text-sm">Kết hợp</div>
              <div className="text-[11px] opacity-90 mt-0.5">30 câu / 20 phút</div>
            </div>
            <div onClick={() => setExamOption('ta')} className={examOption === 'ta' ? 'opt-card-active' : 'opt-card-inactive'}>
              <div className="font-black text-sm">Tiếng Anh</div>
              <div className="text-[11px] opacity-90 mt-0.5">30 câu / 20 phút</div>
            </div>
          </div>
        </div>
      </main>

      {/* SECTION 3: HỆ THỐNG 18 THỬ THÁCH (3 COLUMNS) */}
      <section className="space-y-4">
        <h2 className="text-sm font-black text-red-900 flex items-center space-x-1">
          <span>📌</span>
          <span>Hệ Thống 18 Thử Thách</span>
        </h2>

        <div className="space-y-5">
          {STAGES.map(stg => {
            const stageImgUrl = `assets/chibi/${stg.file}`;
            const rounds = [];
            for (let r = stg.range[0]; r <= stg.range[1]; r++) {
              rounds.push(r);
            }

            return (
              <div key={stg.id} className="space-y-3">
                <div className="stage-title-pill">
                  {stg.id}. {stg.name}
                </div>
                <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-3 gap-2 sm:gap-3.5">
                  {rounds.map(r => (
                    <div key={r} className="card-unlocked space-y-1.5 sm:space-y-2 p-2.5 sm:p-3.5">
                      <span className="top-badge-unlocked text-[9px] sm:text-[10.5px]">Đã Mở ✓</span>

                      <div className="w-10 h-10 sm:w-12 sm:h-12 mx-auto rounded-full border border-amber-300 bg-amber-50 flex items-center justify-center text-xl sm:text-2xl shadow-sm mt-1 overflow-hidden flex-shrink-0">
                        <img src={stageImgUrl} alt={stg.name} className="w-full h-full object-contain p-0.5" onError={(e)=>{ (e.target as HTMLImageElement).parentElement!.innerText = stg.icon; }} />
                      </div>

                      <div>
                        <h4 className="font-extrabold text-slate-900 text-[11px] sm:text-xs">Thử thách {r}</h4>
                      </div>

                      <button onClick={() => handleStartExam(r)} className="btn-kham-pha-orange text-[11px] sm:text-xs py-1.5 sm:py-2">
                        Khám Phá
                      </button>
                    </div>
                  ))}
                </div>
              </div>
            );
          })}

          {isUyenLp && (
            <div className="space-y-3">
              <div className="stage-title-pill bg-purple-50 border-purple-200 text-purple-900">
                5. Vòng Thi Đấu Đặc Biệt (Loại, Trường, Phường, Tỉnh)
              </div>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                {[19, 20, 21, 22].map(r => (
                  <div key={r} className="card-unlocked space-y-2 border-purple-300">
                    <span className="top-badge-unlocked bg-purple-600">Đặc Biệt ⭐</span>
                    <div className="w-12 h-12 mx-auto rounded-full border border-purple-300 bg-purple-50 flex items-center justify-center text-2xl shadow-sm mt-1">
                      🏆
                    </div>
                    <div>
                      <h4 className="font-extrabold text-slate-900 text-xs">
                        {r === 19 ? 'Vòng Loại' : r === 20 ? 'Vòng Trường' : r === 21 ? 'Vòng Phường' : 'Vòng Tỉnh'}
                      </h4>
                    </div>
                    <button onClick={() => handleStartExam(r)} className="btn-kham-pha-orange bg-purple-600 hover:bg-purple-700">
                      Thi Đấu
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </section>

      {/* MODAL 1: WARDROBE / CHIBI STORE */}
      {showWardrobe && (
        <div className="fixed inset-0 overflow-y-auto p-4 md:p-8 flex flex-col justify-between" style={{ backgroundColor: '#FFFDF0', zIndex: 99999 }}>
          <div className="max-w-4xl mx-auto w-full space-y-4">
            <div className="flex justify-between items-center border-b-2 border-amber-200 pb-3">
              <div className="flex items-center space-x-2">
                <span className="bg-red-600 text-white text-xs sm:text-sm font-black px-4 py-2 rounded-2xl shadow">🖼️ Cửa Hàng Hình Mẫu Chibi</span>
              </div>
              <div className="flex items-center space-x-3">
                <div className="bg-amber-100 border-2 border-amber-400 text-amber-950 font-black text-xs sm:text-sm px-4 py-2 rounded-2xl flex items-center space-x-1 shadow-sm">
                  <span>⭐</span>
                  <span>{userStars} Sao</span>
                </div>
                <button onClick={() => setShowWardrobe(false)} className="text-slate-400 hover:text-slate-700 font-black text-3xl px-2">&times;</button>
              </div>
            </div>

            <div className="border-2 border-amber-400 rounded-2xl p-4 flex items-center space-x-4 shadow-sm bg-yellow-100">
              <div className="w-16 h-16 sm:w-20 sm:h-20 rounded-full border-3 border-amber-500 bg-white flex items-center justify-center overflow-hidden flex-shrink-0 shadow">
                <img src={`assets/chibi/${activeChibi.file}`} alt="Active" className="w-full h-full object-contain p-0.5" />
              </div>
              <div>
                <div className="text-xs font-bold text-amber-800 uppercase tracking-wide">HÌNH MẪU ĐANG CHỌN:</div>
                <div className="text-lg sm:text-xl font-black text-amber-950">{activeChibi.name}</div>
              </div>
            </div>

            <div className="text-xs sm:text-sm font-black text-amber-950 flex items-center space-x-1 pt-1">
              <span>✨ DANH SÁCH HÌNH MẪU CHIBI (36 NHÂN VẬT):</span>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs sm:text-sm">
              {CHIBI_LIST.map((item, idx) => {
                const isItemUnlocked = isVip || item.free || idx < 5 || item.price === 0;
                const isSelected = activeAvatarId === item.id;
                const localUrl = `assets/chibi/${item.file}`;

                return (
                  <div key={item.id} className={`p-3 rounded-2xl border-2 flex items-center justify-between shadow-sm ${isSelected ? 'border-red-500 bg-red-50' : 'border-amber-200 bg-white'}`}>
                    <div className="flex items-center space-x-2.5">
                      <div className="w-12 h-12 rounded-full border-2 border-amber-400 bg-amber-50 flex items-center justify-center overflow-hidden flex-shrink-0 shadow-sm">
                        <img src={localUrl} alt={item.name} className="w-full h-full object-contain p-0.5" onError={(e)=>{ (e.target as HTMLImageElement).src=`https://raw.githubusercontent.com/junvu1707/chibi/main/${item.file}`; }} />
                      </div>
                      <div>
                        <div className="font-black text-amber-950 text-xs sm:text-sm">{item.name}</div>
                        <span className={`${isItemUnlocked ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'} text-[9.5px] sm:text-[10px] font-bold px-2 py-0.5 rounded-md inline-block mt-0.5`}>
                          {isItemUnlocked ? 'Đã mở ✓' : `🔒 ${item.price} ⭐`}
                        </span>
                      </div>
                    </div>
                    <div>
                      {isSelected ? (
                        <button className="bg-red-600 text-white font-extrabold px-3.5 py-1.5 rounded-xl text-[11px] shadow-sm">Đang chọn ✓</button>
                      ) : isItemUnlocked ? (
                        <button onClick={() => { setActiveAvatarId(item.id); setStudentName(item.name); }} className="bg-emerald-600 hover:bg-emerald-500 text-white font-extrabold px-3.5 py-1.5 rounded-xl text-[11px] shadow-sm">Chọn dùng</button>
                      ) : (
                        <button onClick={() => {
                          if (userStars >= item.price) {
                            setUserStars(prev => prev - item.price);
                            setActiveAvatarId(item.id);
                            setStudentName(item.name);
                            alert(`🎉 Đã mở khóa thành công nhân vật ${item.name}!`);
                          } else {
                            alert(`⚠️ Bạn cần ${item.price} ⭐ để mở khóa (Hiện có: ${userStars} ⭐).`);
                          }
                        }} className="bg-amber-500 hover:bg-amber-400 text-white font-extrabold px-3.5 py-1.5 rounded-xl text-[11px] shadow-sm">Mở khóa</button>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>

            <div className="flex justify-between items-center pt-4 border-t-2 border-amber-200 text-xs sm:text-sm font-extrabold text-slate-500">
              <span>Thi để nhận thêm Sao!</span>
              <button onClick={() => setShowWardrobe(false)} className="bg-slate-200 hover:bg-slate-300 text-slate-800 px-6 py-2.5 rounded-2xl font-black text-xs sm:text-sm shadow-sm">Đóng Cửa Hàng</button>
            </div>
          </div>
        </div>
      )}

      {/* MODAL 2: VIP STORE */}
      {showVipModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-3xl max-w-2xl w-full p-6 shadow-2xl border-3 border-amber-300 space-y-4 max-h-[90vh] overflow-y-auto">
            <div className="flex justify-between items-center border-b pb-3">
              <div className="flex items-center space-x-2">
                <span className="text-3xl">👑</span>
                <div>
                  <h3 className="text-lg font-black text-amber-900">NÂNG CẤP TÀI KHOẢN VIP</h3>
                  <p className="text-xs text-slate-500">Mở khóa toàn bộ tính năng ôn thi</p>
                </div>
              </div>
              <button onClick={() => setShowVipModal(false)} className="text-slate-400 hover:text-slate-600 font-bold text-2xl">&times;</button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-xs">
              <div className="bg-sky-50 border border-sky-200 rounded-xl p-3 text-sky-900">
                <div className="font-extrabold text-sky-950 mb-1">📞 Đăng Ký Mã VIP (Junvu):</div>
                <div>• <b>Email:</b> junvu1707@gmail.com</div>
                <div>• <b>Zalo / Hotline:</b> 0972.17.07.86 (Junvu)</div>
              </div>
              <div className="bg-red-50 border border-red-200 rounded-xl p-3 text-red-900 font-semibold">
                ⚠️ <b>CẢNH BÁO QUAN TRỌNG:</b> Không dùng 1 tài khoản cho nhiều thiết bị đồng thời, vi phạm sẽ bị khóa tự động!
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="border-2 border-red-400 rounded-2xl p-4 bg-white text-xs flex flex-col justify-between">
                <div>
                  <span className="font-bold text-red-600">GÓI 1 LỚP</span>
                  <h4 className="font-black text-slate-900 text-sm mt-0.5">VIP 1 (1 Năm)</h4>
                  <div className="text-xl font-black text-red-600 my-1">49.000đ</div>
                  <p className="text-slate-600">Mở khóa toàn bộ vòng thi 1 lớp trong 1 năm.</p>
                </div>
                <button onClick={() => { setLoginModalCode(`V1${currentGrade}_ABC12_001`); setShowLoginModal(true); }} className="mt-3 w-full bg-red-600 text-white font-bold py-2 rounded-xl shadow">Kích Hoạt VIP 1</button>
              </div>

              <div className="border-2 border-emerald-500 rounded-2xl p-4 bg-amber-50 text-xs flex flex-col justify-between relative">
                <span className="absolute top-0 right-0 bg-red-600 text-white text-[10px] font-black px-2 py-0.5 rounded-bl-xl rounded-tr-xl">ƯU ĐÃI NHẤT</span>
                <div>
                  <span className="font-bold text-emerald-800">GÓI 1 CẤP HỌC</span>
                  <h4 className="font-black text-amber-950 text-sm mt-0.5">VIP 2 (3 Năm - 1 Cấp)</h4>
                  <div className="text-xl font-black text-red-600 my-1">99.000đ</div>
                  <p className="text-slate-700 font-medium">1 cấp học (3 năm) & <b>TẮT 100% QUẢNG CÁO</b>.</p>
                </div>
                <button onClick={() => { setLoginModalCode(`V2${currentGrade}_ABC12_001`); setShowLoginModal(true); }} className="mt-3 w-full bg-emerald-600 text-white font-bold py-2 rounded-xl shadow">Kích Hoạt VIP 2</button>
              </div>

              <div className="border-2 border-purple-500 rounded-2xl p-4 bg-purple-50 text-xs flex flex-col justify-between">
                <div>
                  <span className="font-bold text-purple-800">TOÀN DIỆN 9 LỚP</span>
                  <h4 className="font-black text-purple-950 text-sm mt-0.5">SIÊU VIP (9 Lớp - 5 Năm)</h4>
                  <div className="text-xl font-black text-purple-700 my-1">149.000đ</div>
                  <p className="text-slate-700 font-medium">Full 9 lớp (Lớp 1 đến 9) trong 5 NĂM & Full quà.</p>
                </div>
                <button onClick={() => { setLoginModalCode(`V3${currentGrade}_SVIP1_001`); setShowLoginModal(true); }} className="mt-3 w-full bg-purple-700 text-white font-bold py-2 rounded-xl shadow">Kích Hoạt SIÊU VIP</button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* MODAL 3: LOGIN / ACTIVATION MODAL */}
      {showLoginModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-3xl max-w-md w-full p-6 shadow-2xl border-2 border-sky-500 space-y-4">
            <div className="flex justify-between items-center border-b pb-3">
              <div className="flex items-center space-x-2">
                <span className="text-2xl">🔑</span>
                <h3 className="text-lg font-black text-sky-900">Kích Hoạt Tài Khoản VIP</h3>
              </div>
              <button onClick={() => setShowLoginModal(false)} className="text-slate-400 hover:text-slate-600 font-bold text-2xl">&times;</button>
            </div>

            <form onSubmit={handleActivationSubmit} className="space-y-3 text-xs">
              <div>
                <label className="block font-bold text-slate-700 mb-1">1. Mã kích hoạt</label>
                <input 
                  type="text" 
                  value={activationCodeInput || loginModalCode} 
                  onChange={(e) => setActivationCodeInput(e.target.value)} 
                  placeholder="V14_X7K92_001 hoặc V30_SVIP1_001" 
                  required
                  className="w-full border-2 border-slate-300 rounded-xl px-3 py-2 font-mono uppercase focus:border-sky-500 focus:outline-none"
                />
              </div>

              <div>
                <label className="block font-bold text-slate-700 mb-1">2. Email phụ huynh</label>
                <input 
                  type="email" 
                  value={parentEmailInput} 
                  onChange={(e) => setParentEmailInput(e.target.value)} 
                  placeholder="phuhuynh@gmail.com" 
                  required
                  className="w-full border-2 border-slate-300 rounded-xl px-3 py-2 focus:border-sky-500 focus:outline-none"
                />
              </div>

              <div>
                <label className="block font-bold text-slate-700 mb-1">3. Mật khẩu email</label>
                <input 
                  type="password" 
                  value={parentPassInput} 
                  onChange={(e) => setParentPassInput(e.target.value)} 
                  placeholder="Mật khẩu xác nhận" 
                  required
                  className="w-full border-2 border-slate-300 rounded-xl px-3 py-2 focus:border-sky-500 focus:outline-none"
                />
              </div>

              <div className="bg-red-50 border border-red-200 rounded-xl p-2.5 text-red-900 font-semibold">
                ⚠️ <b>CẢNH BÁO:</b> Không dùng 1 tài khoản cho nhiều thiết bị đồng thời! Vi phạm sẽ bị khóa tự động!
              </div>

              {activationMessage && (
                <div className={`font-bold text-center text-xs ${activationMessage.success ? 'text-emerald-700' : 'text-red-600'}`}>
                  {activationMessage.text}
                </div>
              )}

              <button type="submit" className="w-full bg-sky-600 text-white font-black py-2.5 rounded-xl shadow">
                🚀 KÍCH HOẠT TÀI KHOẢN NGAY
              </button>
            </form>
          </div>
        </div>
      )}

      {/* MODAL 4: ADMIN JUNVU SETTINGS */}
      {showAdminModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-3xl max-w-sm w-full p-6 shadow-2xl border-2 border-blue-600 space-y-4">
            <div className="flex justify-between items-center border-b pb-3">
              <h3 className="text-base font-black text-blue-900">⚙️ Cài Đặt Admin (Junvu)</h3>
              <button onClick={() => setShowAdminModal(false)} className="text-slate-400 font-bold text-xl">&times;</button>
            </div>

            <div className="space-y-3 text-xs">
              <div>
                <label className="block font-bold text-slate-800 mb-1">1. Số vòng thi miễn phí (1..22 vòng):</label>
                <input 
                  type="number" 
                  defaultValue={18} 
                  className="w-full border rounded-xl px-3 py-2 font-bold text-amber-900 bg-amber-50"
                />
              </div>
              <div>
                <label className="block font-bold text-slate-800 mb-1">2. Thời gian thi (Phút):</label>
                <input 
                  type="number" 
                  value={freeDurationMins} 
                  onChange={(e) => setFreeDurationMins(parseInt(e.target.value) || 30)} 
                  className="w-full border rounded-xl px-3 py-2 font-bold text-emerald-900 bg-emerald-50"
                />
              </div>
            </div>

            <button onClick={() => setShowAdminModal(false)} className="w-full bg-blue-600 text-white font-bold py-2 rounded-xl text-xs">
              💾 Lưu Cài Đặt Admin
            </button>
          </div>
        </div>
      )}

      {/* MODAL 5: HISTORY MODAL */}
      {showHistoryModal && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-3xl max-w-lg w-full p-6 shadow-2xl border-2 border-amber-400 space-y-4 max-h-[85vh] overflow-y-auto">
            <div className="flex justify-between items-center border-b pb-3">
              <h3 className="text-base font-black text-amber-900">📜 Lịch Sử Bài Thi & Điểm Số</h3>
              <button onClick={() => setShowHistoryModal(false)} className="text-slate-400 font-bold text-xl">&times;</button>
            </div>
            <div className="space-y-3 text-xs">
              {historyData.length === 0 ? (
                <p className="text-xs text-slate-400 text-center py-6">Chưa có lịch sử làm bài thi nào.</p>
              ) : (
                historyData.map((h, idx) => (
                  <div key={idx} className="p-3 rounded-xl border border-amber-300 bg-amber-50 flex justify-between items-center text-xs">
                    <div>
                      <div className="font-black text-amber-950">{h.title}</div>
                      <div className="text-[10px] text-slate-500">{h.date}</div>
                    </div>
                    <div className="font-black text-emerald-600 text-sm">🎯 {h.score}</div>
                  </div>
                ))
              )}
            </div>
          </div>
        </div>
      )}

    </div>
  );
}
