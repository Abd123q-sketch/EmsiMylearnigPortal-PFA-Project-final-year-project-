document.addEventListener('DOMContentLoaded', () => {
    const quizForm = document.getElementById('quiz-form');
    const resultsContainer = document.getElementById('results-container');
    const retakeQuizBtn = document.getElementById('retake-quiz-btn');
    const quizBody = document.querySelector('.quiz-body');

    if (quizForm) {
        quizForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const quizId = quizForm.dataset.quizId;
            const formData = new FormData(quizForm);
            const answers = {};
            // Collect answers, ensuring unanswered questions are included
            quizForm.querySelectorAll('.question-block').forEach(block => {
                const questionId = block.id.replace('question-block-', '');
                const questionKey = `question-${questionId}`;
                answers[questionKey] = formData.get(questionKey) || null;
            });

            try {
                const response = await fetch(`/quiz/submit/${quizId}`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(answers),
                });

                const results = await response.json();
                if (!response.ok) {
                    // Afficher le message d'erreur retourné par le backend si présent
                    if (results && results.error) {
                        alert(results.error);
                    } else {
                        alert('Une erreur est survenue lors de la soumission du quiz.');
                    }
                    return;
                }

                displayResults(results);

            } catch (error) {
                console.error('Erreur lors de la soumission du quiz:', error);
                alert('Une erreur est survenue lors de la soumission du quiz.');
            }
        });
    }

    function displayResults(results) {
        // Déplacer les résultats en haut du corps du quiz
        quizBody.prepend(resultsContainer);
        resultsContainer.style.display = 'block';

        // Mettre à jour le résumé du score
        const scorePercentageEl = resultsContainer.querySelector('.score-percentage');
        const scoreSummaryEl = resultsContainer.querySelector('.score-summary');
        const feedbackMessageEl = resultsContainer.querySelector('.feedback-message');
        
        scorePercentageEl.textContent = `${Math.round(results.score)}%`;

        const passed = results.score >= 50; // Note de passage de 50%
        if (passed) {
            scoreSummaryEl.classList.remove('failed');
            feedbackMessageEl.textContent = 'Félicitations, vous avez réussi !';
        } else {
            scoreSummaryEl.classList.add('failed');
            feedbackMessageEl.textContent = "Ne vous inquiétez pas, vous pouvez réessayer.";
        }

        // Afficher le feedback pour chaque question
        results.questionResults.forEach(res => {
            const questionBlock = document.getElementById(`question-block-${res.questionId}`);
            const feedbackBlock = questionBlock.querySelector('.feedback-block');
            
            const correctAnswer = res.correctAnswer;
            const userAnswer = res.userAnswer;

            // Mettre en évidence la bonne réponse et la réponse de l'utilisateur
            questionBlock.querySelectorAll('.option').forEach(opt => {
                const radio = opt.querySelector('input[type="radio"]');
                const label = opt.querySelector('label');
                const optionValue = radio.value;

                // Griser toutes les options
                radio.disabled = true;

                if (optionValue === correctAnswer && passed) {
                    opt.classList.add('correct-answer');
                }
                
                if (optionValue === userAnswer && !res.correct) {
                    opt.classList.add('incorrect-answer');
                }
            });

            // Afficher le bloc de feedback
            if (res.correct) {
                feedbackBlock.innerHTML = `<i class=\"fas fa-check-circle\"></i> Correct !`;
                feedbackBlock.classList.add('correct');
            } else {
                if (passed) {
                    feedbackBlock.innerHTML = `<i class=\"fas fa-times-circle\"></i> Incorrect. La bonne réponse était <b>${correctAnswer}</b>.`;
                } else {
                    feedbackBlock.innerHTML = `<i class=\"fas fa-times-circle\"></i> Incorrect.`;
                }
                feedbackBlock.classList.add('incorrect');
            }
            feedbackBlock.style.display = 'block';
        });

        // Cacher le bouton de soumission
        quizForm.querySelector('.submit-btn').style.display = 'none';
        window.scrollTo(0, 0); // Remonter en haut de la page
    }

    if (retakeQuizBtn) {
        retakeQuizBtn.addEventListener('click', () => {
            // Cacher les résultats et réinitialiser le formulaire
            resultsContainer.style.display = 'none';
            quizForm.reset();
            
            // Afficher le bouton de soumission
            quizForm.querySelector('.submit-btn').style.display = 'block';
            
            // Nettoyer tous les feedbacks et styles
            document.querySelectorAll('.feedback-block').forEach(fb => {
                fb.style.display = 'none';
                fb.classList.remove('correct', 'incorrect');
            });
            document.querySelectorAll('.option').forEach(opt => {
                opt.classList.remove('correct-answer', 'incorrect-answer');
                opt.querySelector('input[type="radio"]').disabled = false;
            });
        });
    }
}); 