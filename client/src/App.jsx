import React, { useState, useCallback } from 'react';
import { ThemeProvider }   from './context/ThemeContext';
import { AppProvider, useAppState, useAppActions } from './context';
import LoginPage           from './components/LoginPage';
import RegisterPage        from './components/RegisterPage';
import Navbar              from './components/Navbar';
import ReservationHomePage from './components/ReservationHomePage';
import InitiateStep1Page   from './components/InitiateStep1Page';
import InitiateStep2Page   from './components/InitiateStep2Page';
import ReservationStep3Page from './components/ReservationStep3Page';
import ReservationStep4Page from './components/ReservationStep4Page';
import ReservationStep5Page from './components/ReservationStep5Page';
import DiagnosticsView     from './components/DiagnosticsView';
import FundingRoundPage    from './components/FundingRoundPage';
import ApplicationDashboard from './components/ApplicationDashboard';
import { createReservation, updateReservation, submitReservation, initiateReservation, getReservationById, parseReservationNotes } from './services/reservationService';

function AppShell() {
  const { user }   = useAppState();
  const { logout } = useAppActions();

  /* ── View routing ── */
  const [currentView, setCurrentView] = useState('funding-rounds');

  /* ── Wizard step data ── */
  const [step1Data, setStep1Data] = useState(null);
  const [step2Data, setStep2Data] = useState(null);
  const [step3Data, setStep3Data] = useState(null);
  const [step4Data, setStep4Data] = useState(null);

  /* ── Active reservation ── */
  const [reservationId, setReservationId]     = useState(null);
  const [reservation, setReservation]         = useState(null);
  const [selectedRoundData, setSelectedRound] = useState(null);
  const [initiating, setInitiating] = useState(false);

  const handleViewReservation = useCallback(async (id) => {
    console.log('handleViewReservation called with ID:', id);
    setReservationId(id);
    try {
      const res = await getReservationById(id);
      console.log('Reservation loaded:', res);
      setReservation(res);
      const notes = parseReservationNotes(res.notes);
      setStep1Data({
        memberName: res.institutionName,
        projectName: notes.projectName || res.projectName || '',
        memberNumber: notes.memberNumber,
        memberAddress: notes.memberAddress,
        memberCity: notes.memberCity,
        memberState: notes.memberState,
        memberZip: notes.memberZip,
        projectDescription: notes.projectDescription,
        projectAddress: notes.projectAddress,
        projectCity: notes.projectCity,
        projectState: notes.projectState,
        projectZip: notes.projectZip,
        projectCounty: notes.projectCounty
      });
      setStep2Data({
        requestedAmount: res.totalAmount,
        amiPercent: res.setAsidePercentage,
        subsidyType: notes.subsidyType,
        totalDevelopmentCost: notes.totalDevelopmentCost,
        numberOfUnits: notes.numberOfUnits,
        affordableUnits: notes.affordableUnits,
        sponsorName: notes.sponsorName,
        sponsorType: notes.sponsorType,
        sponsorEin: notes.sponsorEin,
        contactFirstName: notes.contactFirstName,
        contactLastName: notes.contactLastName,
        contactTitle: notes.contactTitle,
        contactEmail: notes.contactEmail,
        contactPhone: notes.contactPhone,
        constructionType: notes.constructionType,
        expectedStartDate: notes.expectedStartDate,
        expectedEndDate: notes.expectedEndDate,
        notes: notes.additionalNotes
      });
      setStep3Data(notes.step3 || null);
      setStep4Data(notes.step4 || null);
      console.log('Setting currentView to reservation-home');
      setCurrentView('reservation-home');
    } catch (err) {
      console.error('Failed to load reservation for viewing:', err);
    }
  }, []);

  const handleInitiateReservation = useCallback(async (s2) => {
    if (!step1Data || !s2) return;
    setInitiating(true);
    try {
      const payload = initiateReservation(
        user?.username || 'unknown',
        step1Data,
        s2,
        selectedRoundData ?? null
      );
      const created = await createReservation(payload);
      setStep2Data(s2);
      setReservationId(created?.id ?? null);
      setReservation(created ?? null);
      setStep3Data(null);
      setStep4Data(null);
      setCurrentView('reservation-home');
    } catch (err) {
      console.error('Failed to initiate reservation:', err);
    } finally {
      setInitiating(false);
    }
  }, [user, step1Data, selectedRoundData]);

  const handleSaveStepData = useCallback(async (stepNum, data) => {
    if (!reservationId) return;
    try {
      const notesObj = parseReservationNotes(reservation?.notes);
      const payload = {
        ...initiateReservation(user?.username, step1Data, step2Data, selectedRoundData),
        notes: JSON.stringify({
          ...notesObj,
          ...(stepNum === 3 ? { step3: data } : {}),
          ...(stepNum === 4 ? { step4: data } : {}),
        }),
        projectName: step1Data?.projectName || ''
      };
      const updated = await updateReservation(reservationId, payload);
      setReservation(updated);
      if (stepNum === 3) setStep3Data(data);
      if (stepNum === 4) setStep4Data(data);
      setCurrentView('reservation-home');
    } catch (err) {
      console.error(`Failed to save step ${stepNum}:`, err);
    }
  }, [reservationId, reservation, user, step1Data, step2Data, selectedRoundData]);

  function handleNavigateToStep(stepNum) {
    switch (stepNum) {
      case 1: setCurrentView('initiate-step-1'); break;
      case 2: setCurrentView('initiate-step-2'); break;
      case 3: setCurrentView('reservation-step-3'); break;
      case 4: setCurrentView('reservation-step-4'); break;
      case 5: setCurrentView('reservation-step-5'); break;
      default: break;
    }
  }

  function handleStartNewReservation() {
    setStep1Data(null);
    setStep2Data(null);
    setStep3Data(null);
    setStep4Data(null);
    setReservationId(null);
    setReservation(null);
    setCurrentView('initiate-step-1');
  }

  if (!user) {
    return currentView === 'register'
      ? <RegisterPage onRegisterSuccess={() => setCurrentView('login')} onGoToLogin={() => setCurrentView('login')} />
      : <LoginPage    onLoginSuccess={() => setCurrentView('funding-rounds')} onGoToRegister={() => setCurrentView('register')} />;
  }

  const renderView = () => {
    switch (currentView) {
      case 'funding-rounds':
        return (
          <FundingRoundPage
            onInitiateNew={(round) => {
              setSelectedRound(round ?? null);
              handleStartNewReservation();
            }}
            onViewReservation={handleViewReservation}
            onViewMyReservations={() => setCurrentView('my-reservations')}
          />
        );
      case 'my-reservations':
        return (
          <ApplicationDashboard onViewReservation={handleViewReservation} />
        );
      case 'reservation-home':
        return (
          <ReservationHomePage
            reservationId={reservationId}
            step1Data={step1Data}
            step2Data={step2Data}
            onNavigateToStep={(step) => {
              if (step === 'funding-rounds') setCurrentView('funding-rounds');
              else if (step === 'my-reservations') setCurrentView('my-reservations');
              else handleNavigateToStep(step);
            }}
            onNavigateToInitiate={handleStartNewReservation}
            onSubmitSuccess={() => setCurrentView('funding-rounds')}
          />
        );
      case 'initiate-step-1':
        return <InitiateStep1Page savedData={step1Data} onContinue={(d) => { setStep1Data(d); setCurrentView(reservationId ? 'reservation-home' : 'initiate-step-2'); }} onCancel={() => setCurrentView('funding-rounds')} />;
      case 'initiate-step-2':
        return <InitiateStep2Page savedData={step2Data} loading={initiating} onContinue={(d) => { if (reservationId) { setStep2Data(d); setCurrentView('reservation-home'); } else { handleInitiateReservation(d); } }} onBack={() => setCurrentView('initiate-step-1')} />;
      case 'reservation-step-3':
        return <ReservationStep3Page savedData={step3Data} onSave={(d) => handleSaveStepData(3, d)} onBack={() => setCurrentView('reservation-home')} />;
      case 'reservation-step-4':
        return <ReservationStep4Page savedData={step4Data} onSave={(d) => handleSaveStepData(4, d)} onBack={() => setCurrentView('reservation-home')} />;
      case 'reservation-step-5':
        return <ReservationStep5Page reservation={reservation} step1={step1Data} step2={step2Data} step3={step3Data} step4={step4Data} submitting={initiating} onSubmit={async () => { setInitiating(true); try { await submitReservation(reservationId); setCurrentView('reservation-home'); } catch (err) { alert(err.message); } finally { setInitiating(false); } }} onBack={() => setCurrentView('reservation-home')} />;
      case 'diagnostics':
        return <DiagnosticsView />;
      default:
        return <FundingRoundPage onInitiateNew={(round) => { setSelectedRound(round); handleStartNewReservation(); }} onViewReservation={handleViewReservation} />;
    }
  };

  return (
    <div className="app-shell">
      <div className="app-main">
        <Navbar user={user} onLogout={logout} onNavigate={setCurrentView} activeView={currentView} />
        <main className="app-content">{renderView()}</main>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <AppProvider>
      <ThemeProvider>
        <AppShell />
      </ThemeProvider>
    </AppProvider>
  );
}