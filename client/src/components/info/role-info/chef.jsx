import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

export default function Chef({ onChange }) {
    const [pairs, setPairs] = useState("0");

    useEffect(() => {
        onChange({ info: { pairs: "0" }, summary: "There are 0 pairs of evil players" });
    }, []);

    function handlePairsChange(e) {
        setPairs(e.target.value);
        onChange({ info: { pairs: e.target.value }, summary: `There are ${e.target.value} pairs of evil players` });
    }
    
    return (
        <>
        <Form.Group>
            <Form.Label>Pairs</Form.Label>
            <Form.Select value={pairs} onChange={handlePairsChange}>
                <option value={0}>0</option>
                <option value={1}>1</option>
                <option value={2}>2</option>
                <option value={3}>3</option>
            </Form.Select>
        </Form.Group>
        </>
    )
}