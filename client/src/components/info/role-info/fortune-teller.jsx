import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import PlayerSelect from '../../player-select';

export default function FortuneTeller({ players, onChange }) {
    const [player1, setPlayer1] = useState("1");
    const [player2, setPlayer2] = useState("2");
    const [demon, setDemon] = useState(false);

    useEffect(() => {
        onChange({ info: { player1: "1", player2: "2", demon: false }, summary: `Got a no on ${players[1]} and ${players[2]} (Fortune Teller)` });
    }, []);

    function handlePlayer1Change(e) {
        setPlayer1(e.target.value);
        onChange({ info: { player1: e.target.value, player2, demon }, summary: `Got a ${demon ? "yes" : "no"} on ${players[e.target.value]} and ${players[player2]} (Fortune Teller)` });
    }

    function handlePlayer2Change(e) {
        setPlayer2(e.target.value);
        onChange({ info: { player1, player2: e.target.value, demon }, summary: `Got a ${demon ? "yes" : "no"} on ${players[player1]} and ${players[e.target.value]} (Fortune Teller)` });
    }

    function handleDemonChange(e) {
        setDemon(e.target.checked);
        onChange({ info: { player1, player2, demon: e.target.checked }, summary: `Got a ${e.target.checked ? "yes" : "no"} on ${players[player1]} and ${players[player2]} (Fortune Teller)` });
    }
    
    return (
        <>
        <Form.Group>
            <Form.Label>Player 1</Form.Label>
            <PlayerSelect players={players} value={player1} onChange={handlePlayer1Change} />
        </Form.Group>
        <Form.Group>
            <Form.Label>Player 2</Form.Label>
            <PlayerSelect players={players} value={player2} onChange={handlePlayer2Change} />
        </Form.Group>
        <Form.Group>
            <Form.Label>Read as Demon?</Form.Label>
            <Form.Check checked={demon} onChange={handleDemonChange} />
        </Form.Group>
        </>
    )
}